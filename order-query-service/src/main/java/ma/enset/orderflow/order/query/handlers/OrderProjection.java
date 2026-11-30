package ma.enset.orderflow.order.query.handlers;

import ma.enset.orderflow.api.Domain.*;
import ma.enset.orderflow.order.query.entities.*;
import ma.enset.orderflow.order.query.repositories.*;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ProcessingGroup("order-projection")
@Transactional
public class OrderProjection {
  @org.springframework.context.annotation.Bean
  org.axonframework.eventhandling.ListenerInvocationErrorHandler projectionErrorHandler() {
    return org.axonframework.eventhandling.PropagatingErrorHandler.instance();
  }

  private final PurchaseOrderRepository orders;
  private final OutboxRepository outbox;

  public OrderProjection(PurchaseOrderRepository orders, OutboxRepository outbox) {
    this.orders = orders;
    this.outbox = outbox;
  }

  @EventHandler
  public void on(OrderCreated e, org.axonframework.eventhandling.ReplayStatus replay) {
    PurchaseOrder o = new PurchaseOrder();
    o.id = e.id();
    o.customerId = e.customerId();
    o.customerName = e.customerName();
    o.createdAt = e.createdAt();
    o.deliveryDate = e.deliveryDate();
    o.deliveryAddress = e.deliveryAddress();
    o.status = OrderStatus.CREATED;
    o.lines = e.lines();
    o.total = e.total();
    orders.save(o);
    // L'outbox et la projection sont validées dans la même transaction MySQL.
    if (replay != org.axonframework.eventhandling.ReplayStatus.REPLAY && !outbox.existsById(e.id()))
      outbox.save(new OutboxEntry(e.id(), e.createdAt().toEpochMilli(), e.total()));
  }

  @EventHandler
  public void on(OrderStatusChanged e) {
    PurchaseOrder o = orders.findById(e.id()).orElseThrow();
    o.status = e.status();
    orders.save(o);
  }
}
