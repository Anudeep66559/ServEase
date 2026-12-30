
package com.booking.service_booking.dto;

public class DashboardResponse {

    // User statistics
    private long totalUsers;
    private long totalCustomers;
    private long totalProviders;

    // Service statistics
    private long totalServices;
    private long activeServices;
    private long inactiveServices;

    // Booking statistics
    private long totalBookings;
    private long pendingBookings;
    private long acceptedBookings;
    private long rejectedBookings;
    private long completedBookings;
    private long cancelledBookings;

    public DashboardResponse() {
    }

    public DashboardResponse(
            long totalUsers,
            long totalCustomers,
            long totalProviders,
            long totalServices,
            long activeServices,
            long inactiveServices,
            long totalBookings,
            long pendingBookings,
            long acceptedBookings,
            long rejectedBookings,
            long completedBookings,
            long cancelledBookings) {

        this.totalUsers = totalUsers;
        this.totalCustomers = totalCustomers;
        this.totalProviders = totalProviders;

        this.totalServices = totalServices;
        this.activeServices = activeServices;
        this.inactiveServices = inactiveServices;

        this.totalBookings = totalBookings;
        this.pendingBookings = pendingBookings;
        this.acceptedBookings = acceptedBookings;
        this.rejectedBookings = rejectedBookings;
        this.completedBookings = completedBookings;
        this.cancelledBookings = cancelledBookings;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public long getTotalProviders() {
        return totalProviders;
    }

    public long getTotalServices() {
        return totalServices;
    }

    public long getActiveServices() {
        return activeServices;
    }

    public long getInactiveServices() {
        return inactiveServices;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public long getPendingBookings() {
        return pendingBookings;
    }

    public long getAcceptedBookings() {
        return acceptedBookings;
    }

    public long getRejectedBookings() {
        return rejectedBookings;
    }

    public long getCompletedBookings() {
        return completedBookings;
    }

    public long getCancelledBookings() {
        return cancelledBookings;
    }
}
