package com.dailylife.neighbortool.controller;

import com.dailylife.neighbortool.domain.LoanAgreement;
import com.dailylife.neighbortool.domain.Neighbor;
import com.dailylife.neighbortool.domain.ToolItem;
import com.dailylife.neighbortool.dto.*;
import com.dailylife.neighbortool.service.NeighborToolService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class NeighborToolController {

    private final NeighborToolService service;

    public NeighborToolController(NeighborToolService service) {
        this.service = service;
    }

    @PostMapping("/neighbors")
    public ResponseEntity<Neighbor> registerNeighbor(@Valid @RequestBody RegisterNeighborRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registerNeighbor(req));
    }

    @GetMapping("/neighbors/{handle}")
    public ResponseEntity<Neighbor> getNeighbor(@PathVariable("handle") String handle) {
        return ResponseEntity.ok(service.getNeighbor(handle));
    }

    @PostMapping("/neighbors/{handle}/funds")
    public ResponseEntity<Neighbor> addFunds(@PathVariable("handle") String handle, @Valid @RequestBody AddFundsRequest req) {
        return ResponseEntity.ok(service.addFunds(handle, req));
    }

    @PostMapping("/tools")
    public ResponseEntity<ToolItem> listTool(@Valid @RequestBody ListToolRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.listTool(req));
    }

    @GetMapping("/tools/available")
    public ResponseEntity<List<ToolItem>> listAvailableTools() {
        return ResponseEntity.ok(service.listAvailableTools());
    }

    @PostMapping("/tools/{toolCode}/borrow")
    public ResponseEntity<LoanAgreement> borrowTool(
            @PathVariable("toolCode") String toolCode,
            @Valid @RequestBody BorrowToolRequest req
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.borrowTool(toolCode, req));
    }

    @PostMapping("/loans/{loanCode}/return")
    public ResponseEntity<LoanAgreement> returnTool(
            @PathVariable("loanCode") String loanCode,
            @RequestBody(required = false) ReturnToolRequest req
    ) {
        return ResponseEntity.ok(service.returnTool(loanCode, req));
    }

    @GetMapping("/loans/borrower/{handle}")
    public ResponseEntity<List<LoanAgreement>> getBorrowerLoans(@PathVariable("handle") String handle) {
        return ResponseEntity.ok(service.getBorrowerLoans(handle));
    }
}