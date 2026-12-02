package com.dongyang.travelProject.service;

import com.dongyang.travelProject.entity.*;
import com.dongyang.travelProject.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentalService {

    @Autowired
    private CarrierRepository carrierRepository;
    @Autowired
    private TripPlanRepository tripPlanRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private RentalRepository rentalRepository;

    public int calculateTotalPrice(int dailyPrice, LocalDate start, LocalDate end, String receiveMethod) {
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        if (days < 1) {
            throw new IllegalArgumentException("반납일은 대여 시작일보다 빠를 수 없습니다.");
        }
        int shippingFee = "DELIVERY".equals(receiveMethod) ? 6000 : 0;
        return (int) (days * dailyPrice) + shippingFee;
    }

    @Transactional
    public void addToCart(Long memberId, Long carrierId, Long tripPlanId,
                          LocalDate rentalStart, LocalDate rentalEnd,
                          String receiveMethod, String deliveryAddress, String pickupHub) {

        CarrierEntity carrier = carrierRepository.findById(carrierId).orElse(null);
        if (carrier == null) {
            throw new IllegalArgumentException("존재하지 않는 캐리어입니다.");
        }

        String addressOrHub = resolveAddressOrHub(receiveMethod, deliveryAddress, pickupHub);
        int shippingFee = "DELIVERY".equals(receiveMethod) ? 6000 : 0;
        int totalPrice = calculateTotalPrice(carrier.getDailyPrice(), rentalStart, rentalEnd, receiveMethod);

        tripPlanId = myTripIdOrNull(tripPlanId, memberId);
        String tripTitle = null;
        if (tripPlanId != null) {
            TripPlanEntity trip = tripPlanRepository.findById(tripPlanId).orElse(null);
            if (trip != null) {
                tripTitle = trip.getTitle();
            }
        }

        CartItemEntity item = new CartItemEntity();
        item.setMemberId(memberId);
        item.setTripPlanId(tripPlanId);
        item.setTripTitle(tripTitle);
        item.setCarrierId(carrier.getId());
        item.setCarrierName(carrier.getName());
        item.setSizeInch(carrier.getSizeInch());
        item.setRentalStart(rentalStart);
        item.setRentalEnd(rentalEnd);
        item.setReceiveMethod(receiveMethod);
        item.setAddressOrHub(addressOrHub);
        item.setShippingFee(shippingFee);
        item.setTotalPrice(totalPrice);

        cartItemRepository.save(item);
    }

    @Transactional
    public void rentDirect(MemberEntity member, Long carrierId, Long tripPlanId,
                           LocalDate rentalStart, LocalDate rentalEnd,
                           String receiveMethod, String deliveryAddress, String pickupHub) {

        CarrierEntity carrier = carrierRepository.findById(carrierId).orElse(null);
        if (carrier == null) {
            throw new IllegalArgumentException("존재하지 않는 캐리어입니다.");
        }

        String addressOrHub = resolveAddressOrHub(receiveMethod, deliveryAddress, pickupHub);
        int totalPrice = calculateTotalPrice(carrier.getDailyPrice(), rentalStart, rentalEnd, receiveMethod);

        LocalDate blockStart = "DELIVERY".equals(receiveMethod) ? rentalStart.minusDays(2) : rentalStart;
        LocalDate blockEnd = "DELIVERY".equals(receiveMethod) ? rentalEnd.plusDays(2) : rentalEnd;

        if (rentalRepository.existsOverlappingRental(carrierId, blockStart, blockEnd)) {
            throw new IllegalStateException("선택하신 기간(" + blockStart + " ~ " + blockEnd + ")에 이미 예약된 캐리어입니다.");
        }

        tripPlanId = myTripIdOrNull(tripPlanId, member.getId());
        String tripTitle = null;
        if (tripPlanId != null) {
            TripPlanEntity trip = tripPlanRepository.findById(tripPlanId).orElse(null);
            if (trip != null) {
                tripTitle = trip.getTitle();
            }
        }

        RentalEntity rental = new RentalEntity();
        rental.setOrderGroupId("ORD-" + System.currentTimeMillis());
        rental.setMemberId(member.getId());
        rental.setMemberName(member.getName());
        rental.setTripPlanId(tripPlanId);
        rental.setTripTitle(tripTitle);
        rental.setCarrierId(carrier.getId());
        rental.setCarrierName(carrier.getName());
        rental.setSizeInch(carrier.getSizeInch());
        rental.setTripStart(rentalStart);
        rental.setTripEnd(rentalEnd);
        rental.setBlockStart(blockStart);
        rental.setBlockEnd(blockEnd);
        rental.setReceiveMethod(receiveMethod);
        rental.setAddressOrHub(addressOrHub);
        rental.setTotalPrice(totalPrice);
        rental.setStatus("RESERVED");

        rentalRepository.save(rental);
    }

    @Transactional
    public void checkoutCart(MemberEntity member) {
        List<CartItemEntity> items = cartItemRepository.findByMemberId(member.getId());
        if (items.isEmpty()) {
            throw new IllegalStateException("장바구니가 비어 있습니다.");
        }

        String orderGroupId = "ORD-" + System.currentTimeMillis();

        for (CartItemEntity item : items) {
            LocalDate blockStart = "DELIVERY".equals(item.getReceiveMethod())
                    ? item.getRentalStart().minusDays(2) : item.getRentalStart();
            LocalDate blockEnd = "DELIVERY".equals(item.getReceiveMethod())
                    ? item.getRentalEnd().plusDays(2) : item.getRentalEnd();

            if (rentalRepository.existsOverlappingRental(item.getCarrierId(), blockStart, blockEnd)) {
                throw new IllegalStateException("[" + item.getCarrierName() + "] 상품이 해당 기간에 이미 예약되어 전체 결제가 취소되었습니다.");
            }

            RentalEntity rental = new RentalEntity();
            rental.setOrderGroupId(orderGroupId);
            rental.setMemberId(member.getId());
            rental.setMemberName(member.getName());
            rental.setTripPlanId(item.getTripPlanId());
            rental.setTripTitle(item.getTripTitle());
            rental.setCarrierId(item.getCarrierId());
            rental.setCarrierName(item.getCarrierName());
            rental.setSizeInch(item.getSizeInch());
            rental.setTripStart(item.getRentalStart());
            rental.setTripEnd(item.getRentalEnd());
            rental.setBlockStart(blockStart);
            rental.setBlockEnd(blockEnd);
            rental.setReceiveMethod(item.getReceiveMethod());
            rental.setAddressOrHub(item.getAddressOrHub());
            rental.setTotalPrice(item.getTotalPrice());
            rental.setStatus("RESERVED");

            rentalRepository.save(rental);
        }

        cartItemRepository.deleteAll(items);
    }

    // 연동할 일정이 내 일정일 때만 그 번호를 쓰고, 아니면 연동하지 않음(null)
    private Long myTripIdOrNull(Long tripPlanId, Long memberId) {
        if (tripPlanId == null) return null;
        TripPlanEntity trip = tripPlanRepository.findById(tripPlanId).orElse(null);
        if (trip == null || !trip.getMemberId().equals(memberId)) {
            return null;
        }
        return trip.getId();
    }

    private String resolveAddressOrHub(String receiveMethod, String deliveryAddress, String pickupHub) {
        if ("DELIVERY".equals(receiveMethod)) {
            if (deliveryAddress == null || deliveryAddress.trim().isEmpty()) {
                throw new IllegalArgumentException("택배 배송을 선택하신 경우 배송지 주소를 입력해야 합니다.");
            }
            return deliveryAddress.trim();
        }
        return (pickupHub == null || pickupHub.isBlank()) ? "인천공항 제1터미널" : pickupHub;
    }
}