package com.example.ecommerce.order.service;

import com.example.ecommerce.cart.models.Cart;
import com.example.ecommerce.cart.services.CartService;
import com.example.ecommerce.order.dtos.order.OrderAllDetailsDTO;
import com.example.ecommerce.order.dtos.order.OrderListDTO;
import com.example.ecommerce.order.mappers.order.OrderMapper;
import com.example.ecommerce.order.models.Order;
import com.example.ecommerce.order.models.OrderDetails;
import com.example.ecommerce.order.models.OrderStatus;
import com.example.ecommerce.order.repositories.OrderRepository;
import com.example.ecommerce.order.utils.OrderPaginationCriteria;
import com.example.ecommerce.products.model.Product;
import com.example.ecommerce.products.services.ProductService;
import com.example.ecommerce.products.utils.ProductValidator;
import com.example.ecommerce.shared.exceptions.NotFoundException;
import com.example.ecommerce.shared.utils.BuildPageableUtil;
import com.example.ecommerce.shared.utils.PaginationCriteria;
import com.example.ecommerce.users.models.User;
import com.example.ecommerce.users.services.UserQueryService;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
  private final CartService cartService;
  private final OrderRepository repo;
  private final ProductService productService;
  private final UserQueryService userQueryService;
  private final OrderMapper mapper;

  public Order findEntityByIdOrThrow(Long orderId) {
    return repo.findById(orderId).orElseThrow(() -> new NotFoundException("Order not found"));
  }

  public OrderAllDetailsDTO findByIdOrThrowAndReturnDto(Long orderId) {
    Order order = findEntityByIdOrThrow(orderId);
    return mapper.entityToAllDetailsDTO(order);
  }

  public Order findEntityByIdAndLoadUserOrThrow(Long orderId) {
    return repo.findByIdAndLoadUser(orderId)
        .orElseThrow(() -> new NotFoundException("Order not found"));
  }

  @Transactional
  public OrderAllDetailsDTO createOrder(UUID requestId, String userEmail) {

    User user = userQueryService.findByEmailOrThrow(userEmail);
    Cart cart = cartService.findByUserIdOrCreate(user.getId());
    Set<Map.Entry<Integer, Integer>> products = cart.getItems().entrySet();
    BigDecimal totalAmount = BigDecimal.valueOf(0.0);
    List<OrderDetails> orderDetailsList = new ArrayList<>();
    Order order =
        Order.builder().user(user).status(OrderStatus.PENDING).requestId(requestId).build();
    for (Map.Entry<Integer, Integer> item : products) {
      Product product = productService.findByIdOrThrow(item.getKey().longValue());
      totalAmount = totalAmount.add(product.getPrice());
      ProductValidator.validateAvailabilityAndStock(product, item.getValue());
      orderDetailsList.add(
          OrderDetails.builder().product(product).quantity(item.getValue()).price(product.getPrice()).build());
    }
    order.setOrderDetails(orderDetailsList);
    order.setTotalAmount(totalAmount);

    repo.saveAndFlush(order);
    cartService.cleanItems(user.getId());
    log.atInfo()
        .addKeyValue("event_type", "order_created")
        .addKeyValue("order_id", order.getId())
        .addKeyValue("user_id", user.getId())
        .addKeyValue("total_amount", totalAmount)
        .log("Successfully created order");

    return mapper.entityToAllDetailsDTO(order);
  }

  @Transactional
  public Order setStatus(Long orderId, OrderStatus status) {
    Order order = findEntityByIdOrThrow(orderId);
    String previousStatus = order.getStatus().toString();
    order.setStatus(status);
    repo.saveAndFlush(order);
    log.atInfo()
        .addKeyValue("event_type", "order_status_changed")
        .addKeyValue("order_id", order.getId())
        .addKeyValue("previous_status", previousStatus)
        .addKeyValue("new_status", status.toString())
        .log("Successfully changed order status");

    return order;
  }

  public Page<OrderListDTO> findByStatus(
      OrderStatus status, PaginationCriteria<OrderPaginationCriteria> paginationCriteria) {
    Pageable pageable = BuildPageableUtil.build(paginationCriteria);
    return repo.findByStatus(status, pageable).map(mapper::entityToOrderListDTO);
  }

  public Page<OrderListDTO> findAllUserOrders(
      Long userID, PaginationCriteria<OrderPaginationCriteria> paginationCriteria) {
    Pageable pageable = BuildPageableUtil.build(paginationCriteria);
    return repo.findByUserId(userID, pageable).map(mapper::entityToOrderListDTO);
  }
}
