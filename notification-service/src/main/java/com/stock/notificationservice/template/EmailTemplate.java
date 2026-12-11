package com.stock.notificationservice.template;

public interface EmailTemplate {
    String getSubject();
    String renderHtml();
}