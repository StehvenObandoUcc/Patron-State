package com.lockerflow.domain.behavior;

import com.lockerflow.domain.model.Locker;
import com.lockerflow.domain.model.Parcel;

public class Loaded implements LockerStatus {

    @Override
    public void performDeposit(Locker locker, Parcel parcel) {
        throw new IllegalStateException("El casillero ya está ocupado. No puede almacenar otro paquete.");
    }

    @Override
    public void performWithdrawal(Locker locker, String tokenCode) {
        if (locker.getToken() != null && locker.getToken().isValid(tokenCode)) {
            // Withdrawal successful
            locker.setParcel(null);
            locker.setToken(null);
            locker.changeStatus(new Empty());
        } else {
            throw new IllegalArgumentException("Código de seguridad inválido.");
        }
    }

    @Override
    public void reportIssue(Locker locker) {
        locker.changeStatus(new Broken());
    }
    
    @Override
    public String getStatusName() {
        return "Ocupado";
    }
}
