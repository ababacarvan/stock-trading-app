package com.stock.notificationservice.template;

import lombok.Builder;

@Builder
public class UserRegisteredTemplate implements EmailTemplate {

    private final String firstName;
    private final String lastName;
    private final TemplateEngine engine;

    @Override
    public String getSubject() {
        return "Welcome to Stock Trading Platform!";
    }

    @Override
    public String renderHtml() {
        String body = """
                <h2>Welcome %s %s!</h2>
                <p>Your account has been successfully created.</p>
                <p>You can now enjoy our Stock Trading Platform.</p>
                <p>Thank you for joining us!</p>
                """.formatted(firstName, lastName);
        return engine.render(body);
    }
}