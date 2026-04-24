package com.lockerflow.domain.behavior;

import com.lockerflow.domain.model.Locker;
import com.lockerflow.domain.model.Parcel;

public interface LockerStatus {
    void performDeposit(Locker locker, Parcel parcel);
    void performWithdrawal(Locker locker, String tokenCode);
    void reportIssue(Locker locker);
    String getStatusName();
}
