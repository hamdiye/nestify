package com.nestify.policies;

import com.nestify.core.exception.BusinessRuleException;
import com.nestify.core.exception.DuplicateResourceException;
import com.nestify.core.exception.ForbiddenOperationException;
import com.nestify.entities.House;
import com.nestify.entities.HouseMember;
import com.nestify.entities.User;
import com.nestify.entities.enums.MemberRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;

import com.nestify.helpers.HouseServiceHelper;

@ExtendWith(MockitoExtension.class)
public class HousePolicyTest {
    @Mock
    private HouseServiceHelper houseHelper;
    @InjectMocks
    private HousePolicy housePolicy;


    @Test
    void validateMemberIncludeHouse_whenUserIncludeHouse_shouldThrowDuplicateResourceException(){
        User user = createUser(1L);

        House house = new House();
        house.setId(1L);

        when(houseHelper.isNotMember(house, user.getId())).thenReturn(false);

        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () -> {
            housePolicy.validateMemberIncludeHouse(house, user.getId());
        });

        assertEquals("Kullanıcı bu evin zaten üyesi!", exception.getMessage());

    }

    @Test
    void validateMemberIncludeHouse_whenUserNotIncludeHouse_shouldNotThrowDuplicateResourceException(){
        User user = createUser(1L);

        House house = new House();
        house.setId(1L);

        when(houseHelper.isNotMember(house, user.getId())).thenReturn(true);

        assertDoesNotThrow(() -> {
            housePolicy.validateMemberIncludeHouse(house, user.getId());
        });
    }

    @Test
    void validateMemberNotIncludeHouse_whenUserIsNotMember_shouldThrowForbiddenOperationException(){
        User user = createUser(1L);

        House house = new House();
        house.setId(1L);

        when(houseHelper.isNotMember(house, user.getId())).thenReturn(true);

        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class, () -> {
            housePolicy.validateMemberNotIncludeHouse(house, user.getId());
        });

        assertEquals("Kullanıcı bu evin üyesi değil!", exception.getMessage());

    }

    @Test
    void validateMemberNotIncludeHouse_whenUserIsMember_shouldNotThrowForbiddenOperationException(){
        User user = createUser(1L);

        House house = new House();
        house.setId(1L);

        when(houseHelper.isNotMember(house, user.getId())).thenReturn(false);

        assertDoesNotThrow(() -> {
            housePolicy.validateMemberNotIncludeHouse(house, user.getId());
        });
    }

    @Test
    void validateAdminAuthority_whenMemberIsAdmin_shouldNotThrowForbiddenOperationException(){
        HouseMember houseMember = new HouseMember();
        houseMember.setMemberRole(MemberRole.ADMIN);

        assertDoesNotThrow(() -> {
            housePolicy.validateAdminAuthority(houseMember);
        });
    }

    @Test
    void validateAdminAuthority_whenMemberIsNotAdmin_shouldThrowForbiddenOperationException(){
        HouseMember houseMember = new HouseMember();
        houseMember.setMemberRole(MemberRole.MEMBER);

        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class, () -> {
            housePolicy.validateAdminAuthority(houseMember);
        });

        assertEquals("Kullanıcının bu işlem için yetkisi bulunmamaktadır!", exception.getMessage());
    }

    @Test
    void validateDestroyHouse_whenHouseHasOnlyOneMember_shouldNotThrowBusinessRuleException(){
        House house = new House();
        when(houseHelper.getHouseMemberSize(house)).thenReturn(1);

        assertDoesNotThrow(() -> {
            housePolicy.validateDestroyHouse(house);
        });
    }

    @Test
    void validateDestroyHouse_whenHouseHasOtherMembers_shouldThrowBusinessRuleException(){
        House house = new House();
        when(houseHelper.getHouseMemberSize(house)).thenReturn(3);

        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            housePolicy.validateDestroyHouse(house);
        });

        assertEquals("Evde üyeler varken evi silemezsiniz!", exception.getMessage());
    }

    @Test
    void validateLastAdminConstraint_whenHouseHasOtherMembers_shouldThrowBusinessRuleException(){
        User adminUser = createUser(1L);

        User user2 = createUser(2L);

        House house = new House();

        HouseMember adminMember = addMemberAndGet(house, adminUser, MemberRole.ADMIN);
        addMemberAndGet(house, user2, MemberRole.MEMBER);

        when(houseHelper.getHouseMember(house, adminUser.getId())).thenReturn(adminMember);

        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () ->{
            housePolicy.validateLastAdminConstraint(house, adminUser.getId());
        });

        assertEquals(
                "Evde başka üyeler varken son admin evden ayrılamaz! Lütfen önce başka birini admin yapın.",
                exception.getMessage());

    }

    @Test
    void validateLastAdminConstraint_whenHouseHasOnlyOneMember_shouldNotThrowException(){
        User adminUser = createUser(1L);

        House house = new House();

        HouseMember adminMember = addMemberAndGet(house, adminUser, MemberRole.ADMIN);

        when(houseHelper.getHouseMember(house, adminUser.getId())).thenReturn(adminMember);

        assertDoesNotThrow(() ->{
            housePolicy.validateLastAdminConstraint(house, adminUser.getId());
        });

    }

    @Test
    void validateMemberAddition_whenAdminAddsNewUser_shouldNotThrowException(){
        User adminUser = createUser(1L);

        User newUser = createUser(2L);

        House house = new House();

        HouseMember adminMember = addMemberAndGet(house, adminUser, MemberRole.ADMIN);

        when(houseHelper.isNotMember(house, newUser.getId())).thenReturn(true);
        assertDoesNotThrow(()->{
            housePolicy.validateMemberAddition(house, newUser.getId(), adminMember);
        });
    }

    @Test
    void validateMemberAddition_whenAdminAddsExistingUser_shouldThrowDuplicateResourceException(){
        User adminUser = createUser(1L);

        User newUser =createUser(2L);

        House house = new House();
        HouseMember adminMember = addMemberAndGet(house, adminUser, MemberRole.ADMIN);

        when(houseHelper.isNotMember(house, newUser.getId())).thenReturn(false);

        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, ()->{
            housePolicy.validateMemberAddition(house, newUser.getId(), adminMember);
        });

        assertEquals("Kullanıcı bu evin zaten üyesi!", exception.getMessage());
    }

    @Test
    void validateMemberAddition_whenMemberAddsUser_shouldThrowException(){
        User user = createUser(1L);
        User newUser = createUser(2L);

        House house = new House();

        HouseMember member = addMemberAndGet(house, user, MemberRole.MEMBER);

        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class, ()->{
            housePolicy.validateMemberAddition(house, newUser.getId(), member);
        });

        assertEquals("Kullanıcının bu işlem için yetkisi bulunmamaktadır!", exception.getMessage());
        verifyNoInteractions(houseHelper);
    }

    @Test
    void validateMemberRemoval_whenMemberRemovesSelf_shouldNotThrowException(){
        User user = createUser(1L);

        House house = new House();
        HouseMember member = addMemberAndGet(house, user, MemberRole.MEMBER);

        when(houseHelper.isNotMember(house, user.getId())).thenReturn(false);
        when(houseHelper.getHouseMember(house, user.getId())).thenReturn(member);
        assertDoesNotThrow(() -> {
            housePolicy.validateMemberRemoval(house, user.getId(), member);
        });
    }

    @Test
    void validateMemberRemoval_whenMemberRemovesOthers_shouldThrowException(){
        User user = createUser(1L);

        User user2 = createUser(2L);

        House house = new House();
        HouseMember member = addMemberAndGet(house, user, MemberRole.MEMBER);
        addMemberAndGet(house, user2, MemberRole.MEMBER);

        when(houseHelper.isNotMember(house, user2.getId())).thenReturn(false);

        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class, () -> {
            housePolicy.validateMemberRemoval(house, user2.getId(), member);
        });

        assertEquals("Kullanıcının bu işlem için yetkisi bulunmamaktadır!", exception.getMessage());
        verify(houseHelper, never()).getHouseMember(house, user2.getId());
    }

    @Test
    void validateMemberRemoval_whenAdminRemovesOthers_shouldNotThrowException(){
        User adminUser = createUser(1L);

        User user2 = createUser(2L);

        House house = new House();
        HouseMember adminMember = addMemberAndGet(house, adminUser, MemberRole.ADMIN);
        HouseMember member = addMemberAndGet(house, user2, MemberRole.MEMBER);

        when(houseHelper.isNotMember(house, user2.getId())).thenReturn(false);
        when(houseHelper.getHouseMember(house, user2.getId())).thenReturn(member);

        assertDoesNotThrow(() -> {
            housePolicy.validateMemberRemoval(house, user2.getId(), adminMember);
        });
    }

    @Test
    void validateChangeMemberRole_whenAdminChangesOtherMemberRole_shouldNotThrowException(){
        User adminUser = createUser(1L);

        User user2 = createUser(2L);

        House house = new House();
        HouseMember adminMember = addMemberAndGet(house, adminUser, MemberRole.ADMIN);
        addMemberAndGet(house, user2, MemberRole.MEMBER);

        when(houseHelper.isNotMember(house, user2.getId())).thenReturn(false);

        assertDoesNotThrow(() -> {
            housePolicy.validateChangeMemberRole(house, user2.getId(), adminMember);
        });
    }

    @Test
    void validateChangeMemberRole_whenAdminChangesOtherHouseMemberRole_shouldThrowForbiddenOperationException(){
        User adminUser = createUser(1L);

        User user2 = createUser(2L);

        House house = new House();
        HouseMember adminMember = addMemberAndGet(house, adminUser, MemberRole.ADMIN);

        when(houseHelper.isNotMember(house, user2.getId())).thenReturn(true);

        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class, () -> {
            housePolicy.validateChangeMemberRole(house, user2.getId(), adminMember);
        });

        assertEquals("Kullanıcı bu evin üyesi değil!", exception.getMessage());
    }

    @Test
    void validateChangeMemberRole_whenMemberChangesOtherMemberRole_shouldThrowForbiddenOperationException(){
        User user = createUser(1L);

        User user2 = createUser(2L);

        House house = new House();
        HouseMember member = addMemberAndGet(house, user, MemberRole.MEMBER);
        addMemberAndGet(house, user2, MemberRole.MEMBER);

        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class, () -> {
            housePolicy.validateChangeMemberRole(house, user2.getId(), member);
        });

        assertEquals("Kullanıcının bu işlem için yetkisi bulunmamaktadır!", exception.getMessage());

        verifyNoInteractions(houseHelper);
    }

    private HouseMember addMemberAndGet(House house, User user, MemberRole role){
        house.addMember(user, role);

        return house.getMembers().stream().
                filter(m -> m.getUser().getId().equals(user.getId())).
                findFirst().
                orElseThrow();
    }

    private User createUser(Long id){
        User user = new User();
        user.setId(id);

        return user;
    }
}
