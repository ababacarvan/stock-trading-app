package com.stock.notificationservice.template;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public class OrderExecutedTemplate implements EmailTemplate {

    private final String orderId;
    private final String symbol;
    private final String type;
    private final int quantity;
    private final BigDecimal price;
    private final BigDecimal totalAmount;
    private final TemplateEngine engine;

    @Override
    public String getSubject() {
        return "ORDER EXECUTED - " + type.toUpperCase();
    }

    @Override
    public String renderHtml() {
        String body = """
                <h2>Order Successfully Executed</h2>
                <p>Your <b>%s</b> order for <b>%d</b> shares of <b>%s</b>
                   has been successfully executed.</p>
                <span class="badge-success">EXECUTED</span>
                <table>
                  <tr><td class="label">Order ID</td><td>%s</td></tr>
                  <tr><td class="label">Symbol</td><td>%s</td></tr>
                  <tr><td class="label">Type</td><td>%s</td></tr>
                  <tr><td class="label">Quantity</td><td>%d</td></tr>
                  <tr><td class="label">Price</td><td>%s</td></tr>
                  <tr><td class="label">Total Amount</td><td><b>%s</b></td></tr>
                </table>
                <p>Thank you for using Stock Trading Platform.</p>
                """.formatted(type, quantity, symbol, orderId, symbol, type,
                quantity, price, totalAmount);
        return engine.render(body);
    }
}