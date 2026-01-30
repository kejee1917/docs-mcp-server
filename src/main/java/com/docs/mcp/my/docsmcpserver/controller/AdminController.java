package com.docs.mcp.my.docsmcpserver.controller;

import com.docs.mcp.my.docsmcpserver.service.SwaggerImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final SwaggerImportService importService;

    @GetMapping("/import")
    public String startImport(@RequestParam String url, @RequestParam String name) {
        importService.importSwagger(url, name);
        return "가져오기 성공!";
    }
}