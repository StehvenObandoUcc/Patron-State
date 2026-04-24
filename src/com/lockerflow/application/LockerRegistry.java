package com.lockerflow.application;

import com.lockerflow.domain.behavior.Booked;
import com.lockerflow.domain.behavior.Empty;
import com.lockerflow.domain.model.Locker;
import com.lockerflow.domain.model.Parcel;
import com.lockerflow.domain.model.Role;
import com.lockerflow.domain.model.User;
import com.lockerflow.infrastructure.storage.LockerRepository;
import com.lockerflow.infrastructure.storage.UserRepository;

import java.util.List;
import java.util.Optional;

public class LockerRegistry {
    private final LockerRepository repository;
    private final UserRepository userRepository;

    public LockerRegistry(LockerRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    // Buscamos sin usar null, retornando Optional de un casillero vacío
    public Optional<Locker> findAvailableLocker() {
        return repository.getAll().stream()
                .filter(l -> l.getCurrentStatus() instanceof Empty)
                .findFirst();
    }

    public Optional<Locker> bookLocker(String courierId) {
        User user = userRepository.findById(courierId).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        if (user.getRole() != Role.COURIER) {
            throw new IllegalArgumentException("Solo los mensajeros pueden reservar casilleros.");
        }
        Optional<Locker> available = findAvailableLocker();
        available.ifPresent(locker -> locker.changeStatus(new Booked()));
        return available;
    }

    public Optional<Locker> bookSpecificLocker(String courierId, String lockerId) {
        User user = userRepository.findById(courierId).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        if (user.getRole() != Role.COURIER) {
            throw new IllegalArgumentException("Solo los mensajeros pueden reservar casilleros.");
        }
        Optional<Locker> available = repository.findById(lockerId);
        if (available.isPresent() && available.get().getCurrentStatus() instanceof Empty) {
            available.get().changeStatus(new Booked());
            return available;
        } else {
            throw new IllegalArgumentException("El casillero seleccionado no está vacío o no existe.");
        }
    }

    // Simula el mensajero depositando el paquete en un casillero previamente reservado
    public String processDeposit(String courierId, String lockerId, Parcel parcel) {
        User user = userRepository.findById(courierId).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        if (user.getRole() != Role.COURIER) {
            throw new IllegalArgumentException("Solo los mensajeros pueden depositar paquetes.");
        }
        
        Optional<Locker> lockerOpt = repository.findById(lockerId);
        Locker locker = lockerOpt.orElseThrow(() -> new IllegalArgumentException("Casillero no encontrado"));
        
        locker.deposit(parcel);
        return locker.getToken().getCode(); // Retornamos el código de seguridad generado tras depositar
    }

    // Simula el cliente retirando un paquete usando su token
    public void processWithdrawal(String recipientId, String lockerId, String tokenCode) {
        User user = userRepository.findById(recipientId).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        if (user.getRole() != Role.RECIPIENT) {
            throw new IllegalArgumentException("Solo los clientes pueden retirar paquetes.");
        }
        
        Optional<Locker> lockerOpt = repository.findById(lockerId);
        Locker locker = lockerOpt.orElseThrow(() -> new IllegalArgumentException("Casillero no encontrado"));
        
        locker.withdraw(tokenCode);
    }

    public void createLocker(String lockerId) {
        if (lockerId == null || lockerId.trim().isEmpty()) {
            int count = repository.getAll().size() + 1;
            while(repository.findById("LK-" + String.format("%03d", count)).isPresent()){
                count++;
            }
            lockerId = "LK-" + String.format("%03d", count);
        }
        repository.addLocker(new Locker(lockerId.trim().toUpperCase()));
    }

    public void deleteLocker(String lockerId) {
        Optional<Locker> lOpt = repository.findById(lockerId);
        if (lOpt.isPresent() && !(lOpt.get().getCurrentStatus() instanceof Empty)) {
            throw new IllegalArgumentException("Solo se pueden borrar casilleros vacíos");
        }
        repository.removeLocker(lockerId);
    }

    public List<Locker> getAllLockers() {
        return repository.getAll();
    }
}
