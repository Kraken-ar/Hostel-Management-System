package com.softtechnology.hms.services;

import com.softtechnology.hms.config.AppConfig;
import com.softtechnology.hms.models.Invoice;
import com.softtechnology.hms.models.Payment;
import com.softtechnology.hms.models.Reservation;
import com.softtechnology.hms.models.Room;
import com.softtechnology.hms.repositories.InvoiceRepository;
import com.softtechnology.hms.repositories.PaymentRepository;
import com.softtechnology.hms.repositories.ReservationRepository;
import com.softtechnology.hms.repositories.RoomRepository;
import com.softtechnology.hms.utils.DateUtils;
import java.util.List;
import java.util.Optional;

public class BillingService {

    private final InvoiceRepository invoiceRepository = new InvoiceRepository();
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final ReservationRepository reservationRepository = new ReservationRepository();
    private final RoomRepository roomRepository = new RoomRepository();

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public List<Invoice> getInvoicesByStatus(String status) {
        if (status == null || status.equals("ALL")) return getAllInvoices();
        if (status.equals("UNPAID")) return invoiceRepository.findUnpaid();
        return invoiceRepository.findByStatus(status);
    }

    public List<Invoice> getInvoicesByStatusAndPeriod(String status, String from, String to) {
        return invoiceRepository.findByStatusInDateRange(status, from, to);
    }

    public List<Invoice> searchInvoices(String keyword) {
        if (keyword == null || keyword.isBlank()) return getAllInvoices();
        return invoiceRepository.search(keyword.trim());
    }

    public Optional<Invoice> getInvoiceById(int id) {
        return invoiceRepository.findById(id);
    }

    public Optional<Invoice> getInvoiceByReservation(int reservationId) {
        return invoiceRepository.findByReservationId(reservationId);
    }

    public List<Payment> getPaymentsByInvoice(int invoiceId) {
        return paymentRepository.findByInvoiceId(invoiceId);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Invoice generateInvoice(int reservationId, double discountAmount, double extraCharges, String notes, boolean applyTax) {
        Optional<Reservation> resOpt = reservationRepository.findById(reservationId);
        if (resOpt.isEmpty()) return null;

        Reservation res = resOpt.get();
        Optional<Room> roomOpt = roomRepository.findById(res.getRoomId());
        if (roomOpt.isEmpty()) return null;

        long nights = DateUtils.daysBetween(res.getCheckInDate(), res.getCheckOutDate());
        double subtotal = roomOpt.get().getPricePerNight() * nights + extraCharges;
        double taxAmount = applyTax ? (subtotal - discountAmount) * AppConfig.TAX_RATE : 0.0;
        double totalAmount = subtotal - discountAmount + taxAmount;

        Invoice invoice = new Invoice();
        invoice.setReservationId(reservationId);
        invoice.setGuestId(res.getGuestId());
        invoice.setIssueDate(DateUtils.today());
        invoice.setSubtotal(subtotal);
        invoice.setTaxAmount(taxAmount);
        invoice.setDiscountAmount(discountAmount);
        invoice.setExtraCharges(extraCharges);
        invoice.setTotalAmount(totalAmount);
        invoice.setStatus("PENDING");
        invoice.setNotes(notes);

        int id = invoiceRepository.save(invoice);
        invoice.setId(id);
        return invoice;
    }

    /**
     * Returns the outstanding balance for an invoice: total minus all completed payments.
     * Returns 0 if the invoice does not exist or is already fully paid.
     */
    public double getRemainingBalance(int invoiceId) {
        Optional<Invoice> invOpt = invoiceRepository.findById(invoiceId);
        if (invOpt.isEmpty()) return 0;
        double paid = paymentRepository.sumPaidForInvoice(invoiceId);
        return Math.max(0, round2(invOpt.get().getTotalAmount() - paid));
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public String processPayment(int invoiceId, double amount, String method, String reference, String notes) {
        Optional<Invoice> invOpt = invoiceRepository.findById(invoiceId);
        if (invOpt.isEmpty()) return "Invoice not found";

        Invoice invoice = invOpt.get();
        if (invoice.getStatus().equals("CANCELLED")) return "Cannot pay a cancelled invoice";

        if (amount <= 0)
            return "Payment amount must be greater than zero";

        double remaining = round2(invoice.getTotalAmount() - paymentRepository.sumPaidForInvoice(invoiceId));
        if (round2(amount) > remaining)
            return String.format("Amount ($%.2f) exceeds the remaining balance ($%.2f)", amount, remaining);

        Payment payment = new Payment();
        payment.setInvoiceId(invoiceId);
        payment.setAmount(amount);
        payment.setPaymentDate(DateUtils.nowDatetime());
        payment.setPaymentMethod(method);
        payment.setReferenceNumber(reference);
        payment.setStatus("COMPLETED");
        payment.setNotes(notes);

        paymentRepository.save(payment);

        double totalPaid = paymentRepository.sumPaidForInvoice(invoiceId);
        if (totalPaid >= invoice.getTotalAmount()) {
            invoiceRepository.updateStatus(invoiceId, "PAID");
        } else {
            invoiceRepository.updateStatus(invoiceId, "PARTIALLY_PAID");
        }

        return null;
    }

    public String updateInvoice(Invoice invoice) {
        if (invoice.getId() <= 0) return "Invalid invoice";
        invoiceRepository.save(invoice);
        return null;
    }

    public double getDailyRevenue() {
        return paymentRepository.sumDailyRevenue(DateUtils.today());
    }

    public double getMonthlyRevenue() {
        return paymentRepository.sumMonthlyRevenue(DateUtils.currentMonth());
    }

    public double sumRevenue(String from, String to) {
        return invoiceRepository.sumRevenue(from, to);
    }
}
