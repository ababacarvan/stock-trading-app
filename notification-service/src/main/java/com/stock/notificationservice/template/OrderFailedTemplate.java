package com.stock.notificationservice.template;

import lombok.Builder;

@Builder
public class OrderFailedTemplate implements EmailTemplate {

    private final String symbol;
    private final String reason;
    private final TemplateEngine engine;

    @Override
    public String getSubject() {
        return "ORDER FAILED - " + symbol;
    }

    @Override
    public String renderHtml() {
        String body = """
                <h2>Order Failed</h2>
                <span class="badge-failed">FAILED</span>
                <p>Unfortunately, your order for <b>%s</b> could not be executed.</p>
                <table>
                  <tr><td class="label">Symbol</td><td>%s</td></tr>
                  <tr><td class="label">Reason</td><td>%s</td></tr>
                </table>
                <p>Please check your account and try again.</p>
                """.formatted(symbol, symbol, reason);
        return engine.render(body);
    }
}