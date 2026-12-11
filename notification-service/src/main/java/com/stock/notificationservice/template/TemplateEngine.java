package com.stock.notificationservice.template;

import org.springframework.stereotype.Component;

import java.time.Year;
import java.util.Map;

/**
 * Moteur de rendu HTML basé sur un layout commun.
 * Évite la duplication du header/footer dans chaque template.
 */
@Component
public class TemplateEngine {

    private static final String LAYOUT = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8"/>
              <style>
                body { font-family: Arial, sans-serif; background:#f4f6f8; margin:0; padding:0; }
                .container { max-width:600px; margin:24px auto; background:#ffffff; border-radius:8px;
                             overflow:hidden; box-shadow:0 2px 6px rgba(0,0,0,0.08); }
                .header { background:#1e3a8a; color:#ffffff; padding:20px; text-align:center; }
                .header h1 { margin:0; font-size:20px; }
                .body { padding:24px; color:#1f2937; line-height:1.6; }
                .body h2 { color:#1e3a8a; }
                .body table { width:100%%; border-collapse:collapse; margin:16px 0; }
                .body td { padding:8px; border-bottom:1px solid #e5e7eb; }
                .body td.label { font-weight:bold; color:#374151; width:40%%; }
                .footer { background:#f3f4f6; color:#6b7280; font-size:12px;
                          text-align:center; padding:16px; }
                .badge-success { background:#dcfce7; color:#166534; padding:4px 10px;
                                 border-radius:12px; font-size:12px; font-weight:bold; }
                .badge-failed  { background:#fee2e2; color:#991b1b; padding:4px 10px;
                                 border-radius:12px; font-size:12px; font-weight:bold; }
              </style>
            </head>
            <body>
              <div class="container">
                <div class="header"><h1>Stock Trading Platform</h1></div>
                <div class="body">%s</div>
                <div class="footer">&copy; %d Stock Trading Platform. All rights reserved.</div>
              </div>
            </body>
            </html>
            """;

    public String render(String bodyHtml) {
        return LAYOUT.formatted(bodyHtml, Year.now().getValue());
    }

    public String render(String bodyHtml, Map<String, String> vars) {
        return render(bodyHtml); // hook pour extensions futures (Thymeleaf/FreeMarker)
    }
}