package amitab.cupcake.controller;

import amitab.cupcake.dto.RegisterResponseDto;
import amitab.cupcake.dto.admin.CreateAdminRequestDto;
import amitab.cupcake.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/")
    public ResponseEntity<RegisterResponseDto> registerAdmin(
            @RequestBody @Valid CreateAdminRequestDto body
    ) {
        return ResponseEntity.ok(adminService.registerAdmin(body));
    }
}
