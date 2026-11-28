package com.example.rental.tenant;

import com.example.rental.dto.TenantPaymentResponse;
import com.example.rental.dto.TenantProfileResponse;
import com.example.rental.entity.ChargeStatus;
import com.example.rental.entity.Lease;
import com.example.rental.entity.LeaseStatus;
import com.example.rental.entity.RentCharge;
import com.example.rental.entity.Tenant;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.repository.PaymentRepository;
import com.example.rental.repository.RentChargeRepository;
import com.example.rental.repository.TenantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TenantPortalService {

    private final TenantRepository tenants;
    private final RentChargeRepository charges;
    private final PaymentRepository payments;

    public TenantPortalService(TenantRepository tenants, RentChargeRepository charges, PaymentRepository payments) {
        this.tenants = tenants;
        this.charges = charges;
        this.payments = payments;
    }

    @Transactional(readOnly = true)
    public TenantProfileResponse profile(Long tenantId) {
        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        Lease active = tenant.getLeases().stream()
                .filter(l -> l.getStatus() == LeaseStatus.ACTIVE)
                .findFirst()
                .orElse(null);

        // Same rule as the landlord dashboard: the full amount of each open charge.
        BigDecimal outstanding = charges.findByLeaseTenantIdOrderByDueDateAsc(tenantId).stream()
                .filter(c -> c.getStatus() == ChargeStatus.UNPAID || c.getStatus() == ChargeStatus.PARTIALLY_PAID)
                .map(RentCharge::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new TenantProfileResponse(
                tenant.getFirstName() + " " + tenant.getLastName(),
                active == null ? null : active.getUnit().getProperty().getName(),
                active == null ? null : active.getUnit().getUnitNumber(),
                active == null ? null : active.getEndDate(),
                outstanding,
                null,
                null,
                active == null ? null : active.getUnit().getProperty().getId(),
                active != null && active.getUnit().getProperty().getImagePath() != null
        );
    }

    @Transactional(readOnly = true)
    public List<TenantPaymentResponse> payments(Long tenantId) {
        return payments.findByTenantIdOrderByPaymentDateDesc(tenantId).stream()
                .map(p -> new TenantPaymentResponse(
                        p.getPaymentDate(),
                        p.getAmount(),
                        p.getPaymentMethod().name(),
                        p.getReference()))
                .toList();
    }
}
