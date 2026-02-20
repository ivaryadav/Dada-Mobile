package com.ravi.mobileshop.controller;

import com.ravi.mobileshop.entity.*;
import com.ravi.mobileshop.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@Controller
public class ShopController {

    private final PhoneRepository phoneRepo;
    private final InvoiceRepository invoiceRepo;
    private final CustomerRepository customerRepo;

    public ShopController(PhoneRepository phoneRepo,
                          InvoiceRepository invoiceRepo,
                          CustomerRepository customerRepo) {
        this.phoneRepo = phoneRepo;
        this.invoiceRepo = invoiceRepo;
        this.customerRepo = customerRepo;
    }

    // ================= LOGIN =================
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // ================= DASHBOARD =================
    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("phones", phoneRepo.findAll());
        return "dashboard";
    }

    // ================= ADD PHONE =================
    @PostMapping("/add")
    public String addPhone(Phone phone) {

        if (phone.getQuantity() < 0) {
            phone.setQuantity(0);
        }

        phone.setPurchaseDate(LocalDate.now());
        phoneRepo.save(phone);

        return "redirect:/";
    }

    // ================= DELETE PHONE =================
    @GetMapping("/delete/{id}")
    public String deletePhone(@PathVariable Long id) {
        phoneRepo.deleteById(id);
        return "redirect:/";
    }

    // ================= SELL MULTIPLE PAGE =================
    @GetMapping("/sell-multiple")
    public String sellMultiple(Model model) {
        model.addAttribute("phones", phoneRepo.findAll());
        return "sell-multiple";
    }

    // ================= AUTO INVOICE NUMBER =================
    private String generateInvoiceNumber() {

        var lastInvoice = invoiceRepo.findTopByOrderByIdDesc();

        if (lastInvoice.isEmpty()) {
            return "DM00001";
        }

        String lastNumber = lastInvoice.get().getInvoiceNumber();
        int number = Integer.parseInt(lastNumber.substring(2));
        number++;

        return String.format("DM%05d", number);
    }

    // ================= CREATE INVOICE =================
    @PostMapping("/create-invoice")
    public String createInvoice(
            @RequestParam String name,
            @RequestParam String mobile,
            @RequestParam String gstNumber,
            @RequestParam String address,
            @RequestParam String paymentMethod,
            @RequestParam double paidAmount,
            @RequestParam List<Long> phoneId,
            @RequestParam List<Integer> quantity) {

        // ---- SAVE CUSTOMER ----
        Customer customer = new Customer();
        customer.setName(name);
        customer.setMobile(mobile);
        customer.setGstNumber(gstNumber);
        customer.setAddress(address);
        customerRepo.save(customer);

        // ---- CREATE INVOICE ----
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setCustomer(customer);
        invoice.setPaymentMethod(paymentMethod);

        List<InvoiceItem> items = new ArrayList<>();
        double totalAmount = 0;

        // ---- PROCESS ITEMS ----
        for (int i = 0; i < phoneId.size(); i++) {

            Phone phone = phoneRepo.findById(phoneId.get(i)).orElseThrow();
            int qty = quantity.get(i);

            if (qty < 0) qty = 0;

            // Prevent overselling
            if (qty > phone.getQuantity()) {
                qty = phone.getQuantity();
            }

            if (qty > 0) {

                phone.setQuantity(phone.getQuantity() - qty);
                phoneRepo.save(phone);

                InvoiceItem item = new InvoiceItem();
                item.setPhone(phone);
                item.setQuantity(qty);
                item.setPrice(phone.getSellingPrice());
                item.setTotal(phone.getSellingPrice() * qty);
                item.setInvoice(invoice);

                totalAmount += item.getTotal();
                items.add(item);
            }
        }

        // If no items selected
        if (items.isEmpty()) {
            return "redirect:/sell-multiple";
        }

        // ---- CALCULATE GST & TOTAL ----
        double tax = totalAmount * 0.18;
        double finalAmount = totalAmount + tax;

        if (paidAmount > finalAmount) {
            paidAmount = finalAmount;
        }

        double dueAmount = finalAmount - paidAmount;

        invoice.setTotalAmount(totalAmount);
        invoice.setTaxAmount(tax);
        invoice.setFinalAmount(finalAmount);
        invoice.setPaidAmount(paidAmount);
        invoice.setDueAmount(dueAmount);
        invoice.setItems(items);

        invoiceRepo.save(invoice);

        return "redirect:/invoice/" + invoice.getId();
    }

    // ================= VIEW INVOICE =================
    @GetMapping("/invoice/{id}")
    public String viewInvoice(@PathVariable Long id, Model model) {

        Invoice invoice = invoiceRepo.findById(id).orElseThrow();

        model.addAttribute("invoice", invoice);

        return "invoice";
    }
}
