package com.ticngo.ticngo.service;

import com.ticngo.ticngo.entity.PricingCategory;
import com.ticngo.ticngo.repository.PricingCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PricingService {

    @Autowired
    private PricingCategoryRepository pricingCategoryRepository;

    public List<PricingCategory> findAll() {
        return pricingCategoryRepository.findAll();
    }

    public PricingCategory findById(Long id) {
        return pricingCategoryRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Tarif introuvable : " + id));
    }

    public PricingCategory save(PricingCategory category) {
        recalculateFinalPrice(category);
        return pricingCategoryRepository.save(category);
    }

    public void delete(Long id) {
        pricingCategoryRepository.deleteById(id);
    }

    private void recalculateFinalPrice(PricingCategory category) {
        BigDecimal base = category.getBasePrice();
        int discount = category.getDiscountPercent() != null ? category.getDiscountPercent() : 0;
        if (base != null) {
            BigDecimal reduction = base.multiply(BigDecimal.valueOf(discount))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            category.setFinalPrice(base.subtract(reduction));
        }
    }
}
