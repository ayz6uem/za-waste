package com.za.waste.service;

import com.za.waste.common.enums.RedemptionStatus;
import com.za.waste.common.enums.RewardStatus;
import com.za.waste.common.exception.BusinessException;
import com.za.waste.common.result.BusinessCode;
import com.za.waste.dao.mapper.RewardItemMapper;
import com.za.waste.dao.mapper.RewardRedemptionMapper;
import com.za.waste.dao.mapper.ResidentMapper;
import com.za.waste.entity.RewardItem;
import com.za.waste.entity.RewardRedemption;
import com.za.waste.entity.Resident;
import com.za.waste.entity.dto.RewardRedeemDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RewardService {
    
    private final RewardItemMapper rewardItemMapper;
    private final RewardRedemptionMapper redemptionMapper;
    private final ResidentMapper residentMapper;
    private final PointsService pointsService;
    
    public List<RewardItem> getAvailableRewards() {
        return rewardItemMapper.findAvailable();
    }
    
    public RewardItem getRewardById(Long id) {
        return rewardItemMapper.selectById(id);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public RewardRedemption redeem(Long residentId, RewardRedeemDTO dto) {
        Resident resident = residentMapper.selectById(residentId);
        if (resident == null) {
            throw new BusinessException(BusinessCode.RESIDENT_NOT_FOUND);
        }
        
        RewardItem item = rewardItemMapper.findByIdForUpdate(dto.getRewardItemId())
                .orElseThrow(() -> new BusinessException(BusinessCode.REWARD_NOT_FOUND));
        
        if (item.getStatus() != RewardStatus.AVAILABLE) {
            throw new BusinessException(BusinessCode.REWARD_NOT_AVAILABLE);
        }
        
        if (item.getStock() < dto.getQuantity()) {
            throw new BusinessException(BusinessCode.REWARD_STOCK_INSUFFICIENT);
        }
        
        int totalCost = item.getPointsCost() * dto.getQuantity();
        
        if (resident.getPointsBalance() < totalCost) {
            throw new BusinessException(BusinessCode.POINTS_INSUFFICIENT);
        }
        
        if (item.getLimitPerPerson() != null && item.getLimitPerPerson() > 0) {
            int redeemedCount = rewardItemMapper.countRedemptionsByResidentAndItem(residentId, item.getId());
            if (redeemedCount + dto.getQuantity() > item.getLimitPerPerson()) {
                throw new BusinessException("超出每人兑换限制");
            }
        }
        
        pointsService.deductPoints(residentId, totalCost, "兑换商品: " + item.getName(), null);
        
        rewardItemMapper.decrementStock(item.getId());
        
        RewardRedemption redemption = new RewardRedemption();
        redemption.setResidentId(residentId);
        redemption.setRewardItemId(item.getId());
        redemption.setRewardItemName(item.getName());
        redemption.setRewardItemImage(item.getImage());
        redemption.setQuantity(dto.getQuantity());
        redemption.setPointsCost(totalCost);
        redemption.setStatus(RedemptionStatus.PENDING);
        redemption.setDeliveryAddress(dto.getDeliveryAddress());
        redemption.setContactPerson(dto.getContactPerson());
        redemption.setContactPhone(dto.getContactPhone());
        redemption.setRemark(dto.getRemark());
        redemption.setRedeemedAt(LocalDateTime.now());
        
        redemptionMapper.insert(redemption);
        
        log.info("Reward redeemed: resident={}, item={}, quantity={}, cost={}", 
                residentId, item.getId(), dto.getQuantity(), totalCost);
        
        return redemption;
    }
    
    public List<RewardRedemption> getMyRedemptions(Long residentId, int limit) {
        return redemptionMapper.findByResidentId(residentId, limit);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void cancelRedemption(Long redemptionId, Long residentId) {
        RewardRedemption redemption = redemptionMapper.selectById(redemptionId);
        if (redemption == null) {
            throw new BusinessException(BusinessCode.REDEMPTION_NOT_FOUND);
        }
        
        if (!redemption.getResidentId().equals(residentId)) {
            throw new BusinessException(BusinessCode.FORBIDDEN);
        }
        
        if (!redemption.getStatus().isCancellable()) {
            throw new BusinessException(BusinessCode.REDEMPTION_ALREADY_PROCESSED);
        }
        
        redemption.setStatus(RedemptionStatus.CANCELLED);
        redemption.setCancelledAt(LocalDateTime.now());
        redemption.setCancelReason("用户主动取消");
        redemptionMapper.updateById(redemption);
        
        pointsService.addPoints(residentId, redemption.getPointsCost(), "取消兑换退还积分", redemptionId);
        
        rewardItemMapper.incrementStock(redemption.getRewardItemId());
        
        log.info("Redemption cancelled: resident={}, redemption={}", residentId, redemptionId);
    }
}
