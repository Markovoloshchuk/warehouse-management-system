
package com.wms.admin.controller;

import com.wms.common.web.annotation.WmsRestController;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@WmsRestController("/api/admin")
public class AdminController {

    @GetMapping("/ping")
    public Map<String, String> ping(Authentication authentication) {
        return Map.of(
                "message", "Admin access granted",
                "username", authentication.getName()
        );
    }
}
