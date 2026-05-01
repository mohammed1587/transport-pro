package com.transportpro.auth.domain.valueobject;

public enum Role {
    SUPER_ADMIN, MANAGER, DRIVER, EMPLOYEE;

    public boolean canManageUsers()      { return this == SUPER_ADMIN; }
    public boolean canApproveBookings()  { return this == SUPER_ADMIN || this == MANAGER; }
    public boolean canViewAllTrips()     { return this == SUPER_ADMIN || this == MANAGER; }
    public boolean canDrive()            { return this == DRIVER; }
    public boolean canRequestTransport() { return this == EMPLOYEE || this == MANAGER; }
}
