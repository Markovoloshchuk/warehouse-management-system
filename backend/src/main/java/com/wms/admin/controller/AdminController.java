
package com.wms.admin.controller;

import com.wms.common.web.annotation.CurrentUsername;
import com.wms.common.web.annotation.WmsRestController;

import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@WmsRestController("/api/admin")
public class AdminController {

    @GetMapping("/ping")
    public Map<String, String> ping(
            @CurrentUsername String username
    ) {
        return Map.of(
                "message", "Admin access granted",
                "username", username
        );
    }
}
