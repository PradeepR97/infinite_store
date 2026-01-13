package com.infinitevision.infinite_store.service;

import com.infinitevision.infinite_store.domain.model.enums.*;
import com.infinitevision.infinite_store.dto.OrderResponse;
import com.infinitevision.infinite_store.dto.PlaceOrderRequest;
import com.infinitevision.infinite_store.dto.ReorderItem;
import com.infinitevision.infinite_store.dto.ReorderResponseDTO;
import com.infinitevision.infinite_store.repository.*;
import com.infinitevision.infinite_store.security.JwtService;
import com.infinitevision.infinite_store.util.OrderIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    @Transactional
    public OrderResponse placeOrder(String authorizationHeader,
                                    PlaceOrderRequest request) {

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            log.error("Authorization token missing");
            throw new RuntimeException("Authorization token missing");
        }

        String token = authorizationHeader.substring(7);
        Long tokenUserId = jwtService.extractUserId(token);

        if (tokenUserId == null) {
            log.error("Invalid token");
            throw new RuntimeException("Invalid token");
        }

        userRepository.findById(tokenUserId)
                .orElseThrow(() -> {
                    log.error("User not found: userId={}", tokenUserId);
                    return new RuntimeException("User not found");
                });

        log.info("Placing order for userId={}", tokenUserId);

        Order order = new Order();
        order.setUserId(tokenUserId);

        if (request.getDeliveryAddress() == null ||
                request.getDeliveryAddress().getAddressId() == null) {
            log.error("AddressId is required for userId={}", tokenUserId);
            throw new RuntimeException("AddressId is required");
        }
        order.setAddressId(request.getDeliveryAddress().getAddressId());

        order.setOrderStatus(request.getOrderStatus());
        order.setArrivalTimeInSeconds(request.getArrivalTimeInSeconds());
        order.setDeliveryStatusText(request.getDeliveryStatusText());
        order.setOnTime(request.isOnTime());

        double itemTotal = request.getItems().stream()
                .mapToDouble(PlaceOrderRequest.Item::getTotalPrice)
                .sum();
        double deliveryFee = 40.0;
        double discount = itemTotal * 0.10;
        double grandTotal = itemTotal + deliveryFee - discount;

        order.setItemTotal(itemTotal);
        order.setDeliveryFee(deliveryFee);
        order.setDiscount(discount);
        order.setGrandTotal(grandTotal);

        order.setPaymentMethod(request.getPayment().getPaymentMethod());
        order.setPaymentStatus(request.getPayment().getPaymentStatus());
        order.setPaymentMessage(request.getPayment().getMessage());

        order.setCreatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);
        savedOrder.setOrderId(OrderIdGenerator.generate(savedOrder.getId()));
        orderRepository.save(savedOrder);

        log.info("Order saved successfully: orderId={}", savedOrder.getOrderId());

        request.getItems().forEach(reqItem -> {
            var item = new com.infinitevision.infinite_store.domain.model.enums.OrderItem();
            item.setOrderId(savedOrder.getOrderId());
            item.setProductId(reqItem.getProductId());
            item.setQuantity(reqItem.getQuantity());
            item.setPrice(reqItem.getPrice());
            item.setProductName(reqItem.getProductName());
            item.setTotalPrice(reqItem.getTotalPrice());
            orderItemRepository.save(item);
            log.info("Saved order item: productId={} quantity={} orderId={}",
                    reqItem.getProductId(), reqItem.getQuantity(), savedOrder.getOrderId());
        });

        List<Long> orderedProductIds = request.getItems()
                .stream()
                .map(PlaceOrderRequest.Item::getProductId)
                .toList();

        cartService.removeOrderedItemsFromCart(tokenUserId, orderedProductIds);
        log.info("Removed ordered items from cart for userId={}: productIds={}", tokenUserId, orderedProductIds);

        return buildResponse(savedOrder, request, tokenUserId);
    }

    private OrderResponse buildResponse(Order order,
                                        PlaceOrderRequest request,
                                        Long userId) {

        OrderResponse response = new OrderResponse();
        response.setUserId(userId);
        response.setOrderId(order.getOrderId());
        response.setOrderStatus(order.getOrderStatus());
        Integer arrivalTime = order.getArrivalTimeInSeconds();
        response.setArrivalTimeInSeconds(
                arrivalTime != null ? arrivalTime : 0
        );
        response.setDeliveryStatusText(order.getDeliveryStatusText());
        response.setOnTime(order.getOnTime());

        OrderResponse.BillSummary bill = new OrderResponse.BillSummary();
        bill.setItemTotal(order.getItemTotal());
        bill.setDeliveryFee(order.getDeliveryFee());
        bill.setDiscount(order.getDiscount());
        bill.setGrandTotal(order.getGrandTotal());
        response.setBillSummary(bill);

        OrderResponse.Payment payment = new OrderResponse.Payment();
        payment.setPaymentMethod(
                order.getPaymentMethod() != null
                        ? order.getPaymentMethod().name()
                        : null
        );

        payment.setPaymentStatus(order.getPaymentStatus());
        payment.setMessage(order.getPaymentMessage());
        response.setPayment(payment);

        OrderResponse.Address address = new OrderResponse.Address();
        address.setAddressId(request.getDeliveryAddress().getAddressId());
        address.setAddressLine1(request.getDeliveryAddress().getAddressLine1());
        address.setAddressLine2(request.getDeliveryAddress().getAddressLine2());
        address.setLandmark(request.getDeliveryAddress().getLandmark());
        address.setCity(request.getDeliveryAddress().getCity());
        address.setState(request.getDeliveryAddress().getState());
        address.setPincode(request.getDeliveryAddress().getPincode());
        address.setAddressType(request.getDeliveryAddress().getAddressType());
        response.setDeliveryAddress(address);

        OrderResponse.Tracking tracking = new OrderResponse.Tracking();
        tracking.setEnabled(request.getTracking().isEnabled());
        response.setTracking(tracking);

        List<OrderResponse.Item> items = request.getItems().stream().map(i -> {
            OrderResponse.Item item = new OrderResponse.Item();
            item.setProductId(i.getProductId());
            item.setProductName(i.getProductName());
            item.setQuantity(i.getQuantity());
            item.setPrice(i.getPrice());
            item.setTotalPrice(i.getTotalPrice());
            return item;
        }).toList();

        response.setItems(items);

        log.info("Order response built successfully for orderId={}", order.getOrderId());
        return response;
    }
    public List<OrderResponse> getAllOrders(String authorizationHeader) {

        if (!authorizationHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Invalid token");
        }

        String token = authorizationHeader.substring(7);
        Long userId = jwtService.extractUserId(token);

        log.info("Fetching all orders for userId={}", userId);

        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);

        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    private OrderResponse mapToOrderResponse(Order order) {

        OrderResponse response = new OrderResponse();
        response.setUserId(order.getUserId());
        response.setOrderId(order.getOrderId());
        response.setOrderStatus(order.getOrderStatus());
        response.setArrivalTimeInSeconds(order.getArrivalTimeInSeconds());
        response.setDeliveryStatusText(order.getDeliveryStatusText());
        response.setOnTime(order.getOnTime());

        log.info("Mapping order response for orderId={}", order.getOrderId());

        OrderResponse.BillSummary bill = new OrderResponse.BillSummary();
        bill.setItemTotal(order.getItemTotal());
        bill.setDeliveryFee(order.getDeliveryFee());
        bill.setDiscount(order.getDiscount());
        bill.setGrandTotal(order.getGrandTotal());
        response.setBillSummary(bill);

        OrderResponse.Payment payment = new OrderResponse.Payment();
        payment.setPaymentMethod(order.getPaymentMethod().name());
        payment.setPaymentStatus(order.getPaymentStatus());
        payment.setMessage(order.getPaymentMessage());
        response.setPayment(payment);

        if (order.getAddressId() != null) {
            addressRepository.findById(order.getAddressId())
                    .ifPresent(address -> {
                        OrderResponse.Address addr = new OrderResponse.Address();
                        addr.setAddressId(address.getId());
                        addr.setAddressLine1(address.getAddressLine1());
                        addr.setAddressLine2(address.getAddressLine2());
                        addr.setLandmark(address.getLandmark());
                        addr.setCity(address.getCity());
                        addr.setState(address.getState());
                        addr.setPincode(address.getPincode());
                        response.setDeliveryAddress(addr);
                    });
        }

        List<OrderResponse.Item> items = orderItemRepository
                .findByOrderId(order.getOrderId())
                .stream()
                .map(i -> {

                    OrderResponse.Item item = new OrderResponse.Item();
                    item.setProductId(i.getProductId());
                    item.setQuantity(i.getQuantity());
                    item.setPrice(i.getPrice());
                    item.setTotalPrice(i.getPrice() * i.getQuantity());

                    // ✅ ONLY productName (exists in DTO)
                    productRepository.findById(i.getProductId())
                            .ifPresent(p -> item.setProductName(p.getProductName()));

                    return item;
                })
                .toList();

        response.setItems(items);


        // ---------- TRACKING ----------
        OrderResponse.Tracking tracking = new OrderResponse.Tracking();
        tracking.setEnabled(true);
        response.setTracking(tracking);

        return response;
    }


    @Transactional
    public ReorderResponseDTO getReorderDetails(String orderId, Long userId) {

        log.info("Reorder request received for orderId: {}", orderId);

        // 1. Validate order exists
        orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // 2. Fetch order items
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);

        if (orderItems.isEmpty()) {
            throw new RuntimeException("No items found for this order");
        }

        // 3. Fetch user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 4. Get user's cart
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        // 5. Clear existing cart items
        cartItemRepository.deleteByCartId(cart.getId());

        log.info("Existing cart items cleared for userId: {}", userId);

        // 6. Add reorder items to cart
        List<ReorderItem> items = new ArrayList<>();

        for (OrderItem orderItem : orderItems) {

            // 🔹 Fetch product using productId from OrderItem
            Product product = productRepository.findById(orderItem.getProductId())
                    .orElseThrow(() ->
                            new RuntimeException("Product not found: " + orderItem.getProductId())
                    );

            CartItem cartItem = new CartItem();
            cartItem.setUser(user);                     // REQUIRED
            cartItem.setCart(cart);
            cartItem.setProduct(product);               // ENTITY SET
            cartItem.setQuantity(orderItem.getQuantity());
            cartItem.setPrice(orderItem.getPrice());
            cartItem.setMrp(product.getMrp());           // optional, if exists

            cartItemRepository.save(cartItem);

            // Response DTO
            items.add(new ReorderItem(
                    orderItem.getProductId(),
                    orderItem.getProductName(),
                    orderItem.getPrice(),
                    orderItem.getQuantity()
            ));
        }

        log.info("Reorder completed successfully for orderId: {}", orderId);

        return new ReorderResponseDTO(orderId, items);
    }




}
