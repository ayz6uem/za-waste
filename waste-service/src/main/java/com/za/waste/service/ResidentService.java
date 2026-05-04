package com.za.waste.service;

import com.za.waste.common.enums.ResidentLevel;
import com.za.waste.common.exception.BusinessException;
import com.za.waste.common.result.BusinessCode;
import com.za.waste.common.util.JwtUtils;
import com.za.waste.dao.mapper.CommunityMapper;
import com.za.waste.dao.mapper.ResidentMapper;
import com.za.waste.dao.mapper.SupervisorMapper;
import com.za.waste.entity.Community;
import com.za.waste.entity.Resident;
import com.za.waste.entity.Supervisor;
import com.za.waste.entity.dto.LoginVO;
import com.za.waste.entity.dto.ResidentProfileVO;
import com.za.waste.entity.dto.ResidentRegisterDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResidentService {
    
    private final ResidentMapper residentMapper;
    private final SupervisorMapper supervisorMapper;
    private final CommunityMapper communityMapper;
    private final PasswordEncoder passwordEncoder;
    private final PointsService pointsService;
    
    @Transactional(rollbackFor = Exception.class)
    public Resident register(ResidentRegisterDTO dto) {
        residentMapper.findByPhone(dto.getPhone()).ifPresent(r -> {
            throw new BusinessException(BusinessCode.RESIDENT_ALREADY_EXISTS);
        });
        
        Resident resident = new Resident();
        resident.setName(dto.getName());
        resident.setPhone(dto.getPhone());
        resident.setPassword(passwordEncoder.encode(dto.getPassword()));
        resident.setCommunityId(dto.getCommunityId());
        resident.setBuildingId(dto.getBuildingId());
        resident.setUnitNo(dto.getUnitNo());
        resident.setHouseholdId(dto.getHouseholdId());
        resident.setMemberCount(dto.getMemberCount() != null ? dto.getMemberCount() : 1);
        resident.setPointsBalance(0);
        resident.setTotalPointsEarned(0);
        resident.setTotalPointsUsed(0);
        resident.setLevel(ResidentLevel.BRONZE);
        resident.setRegisteredAt(LocalDateTime.now());
        resident.setStatus(1);
        
        residentMapper.insert(resident);
        log.info("Resident registered: {} - {}", resident.getId(), resident.getName());
        
        return resident;
    }
    
    public LoginVO login(String phone, String password, String userType) {
        if ("supervisor".equalsIgnoreCase(userType)) {
            Supervisor supervisor = supervisorMapper.findByPhone(phone)
                    .orElseThrow(() -> new BusinessException(BusinessCode.RESIDENT_NOT_FOUND));
            
            if (!passwordEncoder.matches(password, supervisor.getPassword())) {
                throw new BusinessException(401, "密码错误");
            }
            
            String token = JwtUtils.generateToken(supervisor.getId(), supervisor.getPhone(), "ROLE_SUPERVISOR");
            
            return LoginVO.builder()
                    .userId(supervisor.getId())
                    .name(supervisor.getName())
                    .phone(supervisor.getPhone())
                    .role("SUPERVISOR")
                    .token(token)
                    .expiresAt(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L)
                    .build();
        } else {
            Resident resident = residentMapper.findByPhone(phone)
                    .orElseThrow(() -> new BusinessException(BusinessCode.RESIDENT_NOT_FOUND));
            
            if (!passwordEncoder.matches(password, resident.getPassword())) {
                throw new BusinessException(401, "密码错误");
            }
            
            String token = JwtUtils.generateToken(resident.getId(), resident.getPhone(), "ROLE_RESIDENT");
            
            return LoginVO.builder()
                    .userId(resident.getId())
                    .name(resident.getName())
                    .phone(resident.getPhone())
                    .role("RESIDENT")
                    .token(token)
                    .expiresAt(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L)
                    .build();
        }
    }
    
    @Cacheable(value = "resident", key = "#id")
    public ResidentProfileVO getProfile(Long id) {
        Resident resident = residentMapper.selectById(id);
        if (resident == null) {
            throw new BusinessException(BusinessCode.RESIDENT_NOT_FOUND);
        }
        
        Community community = resident.getCommunityId() != null 
                ? communityMapper.selectById(resident.getCommunityId()) 
                : null;
        
        int expiringPoints = pointsService.getExpiringPoints(id);
        int nextLevelPoints = calculateNextLevelPoints(resident);
        
        return ResidentProfileVO.builder()
                .id(resident.getId())
                .name(resident.getName())
                .phone(resident.getPhone())
                .communityId(resident.getCommunityId())
                .communityName(community != null ? community.getName() : null)
                .buildingId(resident.getBuildingId())
                .unitNo(resident.getUnitNo())
                .householdId(resident.getHouseholdId())
                .memberCount(resident.getMemberCount())
                .pointsBalance(resident.getPointsBalance())
                .totalPointsEarned(resident.getTotalPointsEarned())
                .totalPointsUsed(resident.getTotalPointsUsed())
                .level(resident.getLevel())
                .levelDescription(resident.getLevel().getDescription())
                .nextLevelPoints(nextLevelPoints)
                .registeredAt(resident.getRegisteredAt())
                .expiringPoints(expiringPoints)
                .build();
    }
    
    private int calculateNextLevelPoints(Resident resident) {
        ResidentLevel current = resident.getLevel();
        int total = resident.getTotalPointsEarned();
        
        return switch (current) {
            case BRONZE -> ResidentLevel.SILVER.getMinPoints() - total;
            case SILVER -> ResidentLevel.GOLD.getMinPoints() - total;
            case GOLD -> ResidentLevel.GREEN_HERO.getMinPoints() - total;
            case GREEN_HERO -> 0;
        };
    }
    
    public Resident findById(Long id) {
        return residentMapper.selectById(id);
    }
}
