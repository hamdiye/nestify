package com.nestify.business;

import com.nestify.core.exception.BusinessRuleException;
import com.nestify.core.exception.DuplicateResourceException;
import com.nestify.core.exception.ForbiddenOperationException;
import com.nestify.core.exception.ResourceNotFoundException;
import com.nestify.dataAccess.HouseRepository;
import com.nestify.dataTransferObject.request.*;
import com.nestify.dataTransferObject.response.GetHouseByIdResponseDto;
import com.nestify.dataTransferObject.response.HouseMemberResponseDto;
import com.nestify.entities.House;
import com.nestify.entities.HouseMember;
import com.nestify.entities.User;
import com.nestify.entities.enums.MemberRole;
import com.nestify.helpers.HouseServiceHelper;
import com.nestify.helpers.UserServiceHelper;
import com.nestify.mapper.HouseMapper;
import com.nestify.mapper.UserMapper;
import com.nestify.policies.HousePolicy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HouseManagerTest {
    @Mock
    private HouseRepository houseRepository;
    @Mock
    private UserServiceHelper userHelper;
    @Mock
    private HouseServiceHelper houseHelper;
    @Mock
    private HouseMapper houseMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private HousePolicy housePolicy;
    @InjectMocks
    private HouseManager houseManager;

    @Test
    void addHouse_whenValidRequest_shouldReturnDto(){
        User user = createUser(1L);

        SaveHouseRequestDto houseRequestDto = new SaveHouseRequestDto();
        houseRequestDto.setAddress("Bursa Osmangazi");
        houseRequestDto.setCity("Bursa");
        houseRequestDto.setTitle("Evim");

        House house = createHouse(1L);
        house.setAddress("Bursa Osmangazi");
        house.setCity("Bursa");
        house.setTitle("Evim");

        GetHouseByIdResponseDto houseResponseDto = new GetHouseByIdResponseDto();
        houseResponseDto.setId(1L);
        houseResponseDto.setAddress("Bursa Osmangazi");
        houseResponseDto.setTitle("Evim");
        houseResponseDto.setCity("Bursa");

        when(userHelper.getUserOrThrow(user.getId())).thenReturn(user);
        when(houseRepository.save(any(House.class))).thenReturn(house);
        when(houseMapper.toGetHouseByIdResponseDto(house)).thenReturn(houseResponseDto);

        GetHouseByIdResponseDto responseDto = houseManager.addHouse(user.getId(), houseRequestDto);


        ArgumentCaptor<House> houseCaptor = ArgumentCaptor.forClass(House.class);
        verify(houseRepository).save(houseCaptor.capture());

        House capturedHouse = houseCaptor.getValue();

        assertTrue(capturedHouse.getInviteCode().startsWith("HOUSE-"));
        assertEquals("Evim", capturedHouse.getTitle());
        assertEquals(1, capturedHouse.getMembers().size());
        assertEquals(1, capturedHouse.getEventCategories().size());

        assertEquals(houseResponseDto.getId(), responseDto.getId());
        assertEquals(houseResponseDto.getTitle(), responseDto.getTitle());
        assertEquals(houseResponseDto.getAddress(), responseDto.getAddress());
        assertEquals(houseResponseDto.getCity(), responseDto.getCity());

    }

    @Test
    void getHouses_whenUserHasHouses_shouldReturnHouseDtoList(){
        User user = createUser(1L);

        House house = createHouse(1L);
        house.setAddress("Bursa Osmangazi");
        house.setCity("Bursa");
        house.setTitle("Evim");

        List<House> houses = List.of(house);

        GetHouseByIdResponseDto houseResponseDto = new GetHouseByIdResponseDto();
        houseResponseDto.setId(1L);
        houseResponseDto.setAddress("Bursa Osmangazi");
        houseResponseDto.setTitle("Evim");
        houseResponseDto.setCity("Bursa");

        List<GetHouseByIdResponseDto> houseResponseDtoList = List.of(houseResponseDto);

        when(houseRepository.findByMembersUserId(user.getId())).thenReturn(houses);
        when(houseMapper.toGetHouseByIdResponseDto(house)).thenReturn(houseResponseDto);

        List<GetHouseByIdResponseDto> responseDtoList = houseManager.getHouses(user.getId());

        assertEquals(houseResponseDtoList, responseDtoList);
    }

    @Test
    void getHouses_whenUserHasNoHouses_shouldReturnEmptyList(){
        User user = createUser(1L);

        List<House> houses = List.of();
        List<GetHouseByIdResponseDto> houseResponseDtoList = List.of();

        when(houseRepository.findByMembersUserId(user.getId())).thenReturn(houses);

        List<GetHouseByIdResponseDto> responseDtoList = houseManager.getHouses(user.getId());

        assertEquals(houseResponseDtoList, responseDtoList);
        verifyNoInteractions(houseMapper);

    }

    @Test
    void getHouseById_whenUserIsMember_shouldReturnHouseDto(){
        User user = createUser(1L);

        House house = createHouse(1L);
        house.addMember(user, MemberRole.MEMBER);

        GetHouseByIdResponseDto houseResponseDto = new GetHouseByIdResponseDto();
        houseResponseDto.setId(1L);

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(houseMapper.toGetHouseByIdResponseDto(house)).thenReturn(houseResponseDto);

        GetHouseByIdResponseDto responseDto = houseManager.getHouseById(house.getId(), user.getId());

        assertEquals(houseResponseDto, responseDto);

        verify(housePolicy).validateMemberNotIncludeHouse(house, user.getId());
    }

    @Test
    void getHouseById_whenUserIsNotMember_shouldThrowException(){
        User user = createUser(1L);

        House house = createHouse(1L);

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        doThrow(new ForbiddenOperationException("Kullanıcı bu evin üyesi değil!")).
                when(housePolicy).
                validateMemberNotIncludeHouse(house, user.getId());
        assertThrows(ForbiddenOperationException.class, () -> {
            houseManager.getHouseById(house.getId(), user.getId());
        });
        verifyNoInteractions(houseMapper);
    }

    @Test
    void updateHouse_whenUserIsAdminMember_shouldReturnHouseDto(){
        User adminUser = createUser(1L);

        House house = createHouse(1L);
        house.addMember(adminUser, MemberRole.ADMIN);

        UpdateHouseRequestDto updateHouseRequestDto = new UpdateHouseRequestDto();
        updateHouseRequestDto.setAddress("Bursa Osmangazi");
        updateHouseRequestDto.setCity("Bursa");
        updateHouseRequestDto.setTitle("Evimiz");

        GetHouseByIdResponseDto houseResponseDto = new GetHouseByIdResponseDto();
        houseResponseDto.setId(1L);
        houseResponseDto.setAddress("Bursa Osmangazi");
        houseResponseDto.setCity("Bursa");
        houseResponseDto.setTitle("Evimiz");

        HouseMember adminMember = house.getMembers().
                stream().
                filter(member -> member.getUser().getId().equals(adminUser.getId())).
                findFirst().
                orElseThrow();

        when(userHelper.getUserOrThrow(adminUser.getId())).thenReturn(adminUser);
        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(houseHelper.getHouseMember(house, adminUser.getId())).thenReturn(adminMember);
        when(houseRepository.save(any(House.class))).thenReturn(house);
        when(houseMapper.toGetHouseByIdResponseDto(house)).thenReturn(houseResponseDto);

        GetHouseByIdResponseDto responseDto = houseManager.updateHouse(house.getId(), adminUser.getId(), updateHouseRequestDto);

        assertEquals(houseResponseDto, responseDto);
        assertEquals(updateHouseRequestDto.getAddress(), house.getAddress());
        assertEquals(updateHouseRequestDto.getTitle(), house.getTitle());
        assertEquals(updateHouseRequestDto.getCity(), house.getCity());

    }

    @Test
    void updateHouse_whenUserIsMember_shouldThrowForbiddenOperationException(){
        User user = createUser(1L);

        House house = createHouse(1L);
        house.addMember(user, MemberRole.MEMBER);

        HouseMember member = house.getMembers().
                stream().
                filter(m -> m.getUser().getId().equals(user.getId())).
                findFirst().
                orElseThrow();

        UpdateHouseRequestDto updateHouseRequestDto = new UpdateHouseRequestDto();

        when(userHelper.getUserOrThrow(user.getId())).thenReturn(user);
        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(houseHelper.getHouseMember(house, user.getId())).thenReturn(member);

        doThrow(new ForbiddenOperationException("Kullanıcının bu işlem için yetkisi bulunmamaktadır!")).
                when(housePolicy).
                validateAdminAuthority(member);

        assertThrows(ForbiddenOperationException.class, () ->{
            houseManager.updateHouse(house.getId(), user.getId(), updateHouseRequestDto);
        });

        verifyNoInteractions(houseMapper);
        verifyNoInteractions(houseRepository);
    }

    @Test
    void updateHouse_whenUserIsNotMember_shouldThrowForbiddenOperationException(){
        User user = createUser(1L);
        House house = createHouse(1L);

        UpdateHouseRequestDto updateHouseRequestDto = new UpdateHouseRequestDto();

        when(userHelper.getUserOrThrow(user.getId())).thenReturn(user);
        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(houseHelper.getHouseMember(house, user.getId())).
                thenThrow(new ForbiddenOperationException("Kullanıcı bu evin üyesi değil!")
                );

        assertThrows(ForbiddenOperationException.class, () ->{
            houseManager.updateHouse(house.getId(), user.getId(), updateHouseRequestDto);
        });

        verifyNoInteractions(housePolicy, houseMapper, houseRepository);
    }

    @Test
    void deleteHouse_whenAdminAndOnlyMember_shouldDeleteHouse(){
        User adminUser = createUser(1L);

        House house = createHouse(1L);
        house.addMember(adminUser, MemberRole.ADMIN);

        HouseMember adminMember = house.getMembers().
                stream().
                filter(member -> member.getUser().getId().equals(adminUser.getId())).
                findFirst().
                orElseThrow();

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(houseHelper.getHouseMember(house, adminUser.getId())).thenReturn(adminMember);

        houseManager.deleteHouse(house.getId(), adminUser.getId());

        verify(housePolicy).validateAdminAuthority(adminMember);
        verify(housePolicy).validateDestroyHouse(house);
        verify(houseRepository).delete(house);
    }

    @Test
    void deleteHouse_whenUserIsMember_shouldThrowForbiddenOperationException(){
        User user = createUser(1L);

        House house = createHouse(1L);
        house.addMember(user, MemberRole.MEMBER);

        HouseMember member = house.getMembers().
                stream().
                filter(m -> m.getUser().getId().equals(user.getId())).
                findFirst().
                orElseThrow();

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(houseHelper.getHouseMember(house, user.getId())).thenReturn(member);

        doThrow(new ForbiddenOperationException("Kullanıcının bu işlem için yetkisi bulunmamaktadır!")).
                when(housePolicy).
                validateAdminAuthority(member);

        assertThrows(ForbiddenOperationException.class, () ->{
            houseManager.deleteHouse(house.getId(), user.getId());
        });

        verifyNoInteractions(houseRepository);
    }

    @Test
    void deleteHouse_whenUserIsNotMember_shouldThrowForbiddenOperationException(){
        User user = createUser(1L);
        House house = createHouse(1L);

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(houseHelper.getHouseMember(house, user.getId())).
                thenThrow(new ForbiddenOperationException("Kullanıcı bu evin üyesi değil!")
                );

        assertThrows(ForbiddenOperationException.class,
                () -> houseManager.deleteHouse(house.getId(), user.getId()));

        verifyNoInteractions(housePolicy, houseRepository);
    }

    @Test
    void deleteHouse_whenHouseHasUsers_shouldThrowBusinessRuleException(){
        User user = createUser(1L);

        House house = createHouse(1L);
        house.addMember(user, MemberRole.ADMIN);

        HouseMember member = house.getMembers().
                stream().
                filter(m -> m.getUser().getId().equals(user.getId())).
                findFirst().
                orElseThrow();

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(houseHelper.getHouseMember(house, user.getId())).thenReturn(member);

        doThrow(new BusinessRuleException("Evde üyeler varken evi silemezsiniz!")).
                when(housePolicy).
                validateDestroyHouse(house);

        assertThrows(BusinessRuleException.class, () ->{
            houseManager.deleteHouse(house.getId(), user.getId());
        });

        verifyNoInteractions(houseRepository);

    }

    @Test
    void getUsersOfHouse_whenUserIsMember_shouldReturnMemberDtoList(){
        User user = createUser(1L);

        House house = createHouse(1L);
        house.addMember(user, MemberRole.MEMBER);

        HouseMember member = house.getMembers().
                stream().
                filter(m -> m.getUser().getId().equals(user.getId())).
                findFirst().
                orElseThrow();

        HouseMemberResponseDto memberDto = new HouseMemberResponseDto();

        when(houseHelper.getHouseWithMembersOrThrow(house.getId())).thenReturn(house);
        when(userMapper.toUserSummaryForHouseDto(user, member)).thenReturn(memberDto);

        List<HouseMemberResponseDto> memberDtoList = List.of(memberDto);
        List<HouseMemberResponseDto> responseMemberDtoList = houseManager.getUsersOfHouse(house.getId(), user.getId());

        assertEquals(memberDtoList, responseMemberDtoList);

        verify(housePolicy).validateMemberNotIncludeHouse(house, user.getId());
    }

    @Test
    void getUsersOfHouse_whenUserIsNotMember_shouldThrowForbiddenOperationException(){
        User user = createUser(1L);

        House house = createHouse(1L);

        when(houseHelper.getHouseWithMembersOrThrow(house.getId())).thenReturn(house);
        doThrow(new ForbiddenOperationException("Kullanıcı bu evin üyesi değil!")).
                when(housePolicy).
                validateMemberNotIncludeHouse(house, user.getId());

        assertThrows(ForbiddenOperationException.class, () ->{
            houseManager.getUsersOfHouse(house.getId(), user.getId());
        });

        verifyNoInteractions(userMapper);

    }

    @Test
    void addMemberToHouse_whenUserIsAdmin_shouldReturnHouseDto(){
        User user = createUser(1L);
        User newUser = createUser(2L);

        House house = createHouse(1L);
        house.addMember(user, MemberRole.ADMIN);

        HouseMember member = house.getMembers().
                    stream().
                    filter(m -> m.getUser().getId().equals(user.getId())).
                    findFirst().
                    orElseThrow();

        AddUserToHouseRequestDto newUserDto = new AddUserToHouseRequestDto();
        newUserDto.setUserId(newUser.getId());
        newUserDto.setMemberRole(MemberRole.MEMBER);

        GetHouseByIdResponseDto houseDto = new GetHouseByIdResponseDto();

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(userHelper.getUserOrThrow(newUser.getId())).thenReturn(newUser);
        when(houseHelper.getHouseMember(house, user.getId())).thenReturn(member);
        when(houseRepository.save(house)).thenReturn(house);
        when(houseMapper.toGetHouseByIdResponseDto(house)).thenReturn(houseDto);

        GetHouseByIdResponseDto responseHouseDto = houseManager.addMemberToHouse(house.getId(), newUserDto, user.getId());

        assertEquals(houseDto, responseHouseDto);
        assertEquals(houseDto.getMembers(), responseHouseDto.getMembers());
        assertEquals(2, house.getMembers().size());

        verify(housePolicy).validateMemberAddition(house, newUser.getId(), member);
        verify(houseRepository).save(house);
    }

    @Test
    void addMemberToHouse_whenUserIsNotAdmin_shouldThrowForbiddenOperationException(){
        User user = createUser(1L);
        User newUser = createUser(2L);

        House house = createHouse(1L);
        house.addMember(user, MemberRole.MEMBER);

        HouseMember member = house.getMembers().
                stream().
                filter(m -> m.getUser().getId().equals(user.getId())).
                findFirst().
                orElseThrow();

        AddUserToHouseRequestDto newUserDto = new AddUserToHouseRequestDto();
        newUserDto.setUserId(newUser.getId());
        newUserDto.setMemberRole(MemberRole.MEMBER);

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(userHelper.getUserOrThrow(newUser.getId())).thenReturn(newUser);
        when(houseHelper.getHouseMember(house, user.getId())).thenReturn(member);

        doThrow(new ForbiddenOperationException("Kullanıcının bu işlem için yetkisi bulunmamaktadır!")).
                when(housePolicy).validateMemberAddition(house, newUser.getId(), member);

        assertThrows(ForbiddenOperationException.class, () -> {
                houseManager.addMemberToHouse(house.getId(), newUserDto, user.getId());
        });

        verifyNoInteractions(houseMapper, houseRepository);

    }

    @Test
    void addMemberToHouseByInviteCode_whenInviteCodeIsValid_shouldReturnHouseDto(){
        User user = createUser(1L);

        House house = createHouse(1L);

        JoinHouseByInviteCodeRequestDto joinHouseRequestDto = new JoinHouseByInviteCodeRequestDto();
        GetHouseByIdResponseDto houseByIdResponseDto = new GetHouseByIdResponseDto();

        when(houseHelper.getHouseOrThrowByInviteCode(joinHouseRequestDto.getInviteCode())).thenReturn(house);
        when(userHelper.getUserOrThrow(user.getId())).thenReturn(user);
        when(houseRepository.save(any(House.class))).thenReturn(house);
        when(houseMapper.toGetHouseByIdResponseDto(house)).thenReturn(houseByIdResponseDto);

        GetHouseByIdResponseDto responseHouseDto = houseManager.
                addMemberToHouseByInviteCode(joinHouseRequestDto, user.getId());

        assertEquals(houseByIdResponseDto, responseHouseDto);
        assertEquals(1, house.getMembers().size());

        verify(houseRepository).save(house);
        verify(housePolicy).validateMemberIncludeHouse(house, user.getId());
    }

    @Test
    void addMemberToHouseByInviteCode_whenInviteCodeIsInvalid_shouldThrowResourceNotFoundException(){
        User user = createUser(1L);

        JoinHouseByInviteCodeRequestDto joinHouseRequestDto = new JoinHouseByInviteCodeRequestDto();

        when(houseHelper.getHouseOrThrowByInviteCode(joinHouseRequestDto.getInviteCode())).thenThrow(
                new ResourceNotFoundException("Ev bulunamadı: " + joinHouseRequestDto.getInviteCode())
        );

        assertThrows(ResourceNotFoundException.class, () ->{
            houseManager.addMemberToHouseByInviteCode(joinHouseRequestDto, user.getId());
        });

        verifyNoInteractions(userHelper, housePolicy, houseRepository, houseMapper);
    }

    @Test
    void addMemberToHouseByInviteCode_whenUserIsAlreadyMember_shouldThrowDuplicateResourceException(){
        User user = createUser(1L);
        House house = createHouse(1L);

        JoinHouseByInviteCodeRequestDto joinHouseRequestDto = new JoinHouseByInviteCodeRequestDto();

        when(houseHelper.getHouseOrThrowByInviteCode(joinHouseRequestDto.getInviteCode())).thenReturn(house);
        when(userHelper.getUserOrThrow(user.getId())).thenReturn(user);

        doThrow(new DuplicateResourceException("Kullanıcı bu evin zaten üyesi!")).when(housePolicy).
                validateMemberIncludeHouse(house, user.getId());

        assertThrows(DuplicateResourceException.class, () ->{
            houseManager.addMemberToHouseByInviteCode(joinHouseRequestDto, user.getId());
        });

        verifyNoInteractions(houseRepository, houseMapper);

    }

    @Test
    void removeMemberFromHouse_whenMemberRemovesSelf_shouldReturnHouseDto(){
        User user = createUser(1L);
        House house = createHouse(1L);
        house.addMember(user, MemberRole.MEMBER);

        HouseMember member = house.getMembers().
                                    stream().
                                    filter(m -> m.getUser().getId().equals(user.getId())).
                                    findFirst().
                                    orElseThrow();
        GetHouseByIdResponseDto houseDto = new GetHouseByIdResponseDto();

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(userHelper.getUserOrThrow(user.getId())).thenReturn(user);
        when(houseHelper.getHouseMember(house, user.getId())).thenReturn(member);
        when(houseRepository.save(any(House.class))).thenReturn(house);
        when(houseMapper.toGetHouseByIdResponseDto(house)).thenReturn(houseDto);

        GetHouseByIdResponseDto responseHouseDto = houseManager.removeMemberFromHouse(house.getId(),
                user.getId(),
                user.getId());

        assertEquals(houseDto, responseHouseDto);
        assertEquals(0, house.getMembers().size());

        verify(houseRepository).save(house);
    }

    @Test
    void removeMemberFromHouse_whenAdminRemovesMember_shouldReturnHouseDto() {
        User adminUser = createUser(1L);
        User targetUser = createUser(2L);

        House house = createHouse(1L);
        house.addMember(adminUser, MemberRole.ADMIN);
        house.addMember(targetUser, MemberRole.MEMBER);

        HouseMember adminMember = house.getMembers().
                                        stream().
                                        filter(m -> m.getUser().getId().equals(adminUser.getId())).
                                        findFirst().
                                        orElseThrow();
        GetHouseByIdResponseDto houseDto = new GetHouseByIdResponseDto();


        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(userHelper.getUserOrThrow(targetUser.getId())).thenReturn(targetUser);
        when(houseHelper.getHouseMember(house, adminUser.getId())).thenReturn(adminMember);
        when(houseRepository.save(any(House.class))).thenReturn(house);
        when(houseMapper.toGetHouseByIdResponseDto(house)).thenReturn(houseDto);

        GetHouseByIdResponseDto responseHouseDto = houseManager.removeMemberFromHouse(house.getId(),
                targetUser.getId(),
                adminUser.getId());

        assertEquals(houseDto, responseHouseDto);
        assertEquals(1, house.getMembers().size());

        verify(housePolicy).validateMemberRemoval(house, targetUser.getId(), adminMember);
        verify(houseRepository).save(house);
    }

    @Test
    void removeMemberFromHouse_whenMemberRemovesOthers_shouldThrowForbiddenOperationException(){
        User user = createUser(1L);
        User targetUser = createUser(2L);

        House house = createHouse(1L);
        house.addMember(user, MemberRole.MEMBER);

        HouseMember member = house.getMembers().
                stream().
                filter(m -> m.getUser().getId().equals(user.getId())).
                findFirst().
                orElseThrow();

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(userHelper.getUserOrThrow(targetUser.getId())).thenReturn(targetUser);
        when(houseHelper.getHouseMember(house, user.getId())).thenReturn(member);
        
        doThrow(new ForbiddenOperationException("Kullanıcının bu işlem için yetkisi bulunmamaktadır!")).
                when(housePolicy).validateMemberRemoval(house, targetUser.getId(), member);

        assertThrows(ForbiddenOperationException.class, () -> {
            houseManager.removeMemberFromHouse(house.getId(), targetUser.getId(), user.getId());
        });
        
        verifyNoInteractions(houseRepository, houseMapper);
    }

    @Test
    void changeMemberRole_whenAdminChangesRole_shouldReturnMemberDto(){
        User adminUser = createUser(1L);
        User targetUser = createUser(2L);

        House house = createHouse(1L);
        house.addMember(adminUser, MemberRole.ADMIN);
        house.addMember(targetUser, MemberRole.MEMBER);

        HouseMember adminMember = house.getMembers().
                stream().
                filter(m -> m.getUser().getId().equals(adminUser.getId())).
                findFirst().
                orElseThrow();

        HouseMember targetMember = house.getMembers().
                stream().
                filter(m -> m.getUser().getId().equals(targetUser.getId())).
                findFirst().
                orElseThrow();

        ChangeMemberRoleRequestDto changeMemberRoleDto = new ChangeMemberRoleRequestDto();
        changeMemberRoleDto.setMemberRole(MemberRole.ADMIN);

        HouseMemberResponseDto memberDto = new HouseMemberResponseDto();

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(userHelper.getUserOrThrow(targetUser.getId())).thenReturn(targetUser);
        when(houseHelper.getHouseMember(house, adminUser.getId())).thenReturn(adminMember);
        when(houseHelper.getHouseMember(house, targetUser.getId())).thenReturn(targetMember);
        when(userMapper.toUserSummaryForHouseDto(targetUser, targetMember)).thenReturn(memberDto);

        HouseMemberResponseDto responseMemberDto = houseManager.changeMemberRole(house.getId(),
                targetUser.getId(),
                changeMemberRoleDto,
                adminUser.getId()
        );

        assertEquals(memberDto, responseMemberDto);
        assertEquals(MemberRole.ADMIN, targetMember.getMemberRole());
        assertEquals(memberDto.getName(), responseMemberDto.getName());

        verify(housePolicy).validateChangeMemberRole(house, targetUser.getId(), adminMember);
    }

    @Test
    void changeMemberRole_whenMemberChangesRole_shouldThrowForbiddenOperationException(){
        User user = createUser(1L);
        User targetUser = createUser(2L);

        House house = createHouse(1L);
        house.addMember(user, MemberRole.MEMBER);
        house.addMember(targetUser, MemberRole.MEMBER);

        HouseMember member = house.getMembers().
                stream().
                filter(m -> m.getUser().getId().equals(user.getId())).
                findFirst().
                orElseThrow();

        ChangeMemberRoleRequestDto changeMemberRoleDto = new ChangeMemberRoleRequestDto();
        changeMemberRoleDto.setMemberRole(MemberRole.ADMIN);

        when(houseHelper.getHouseOrThrow(house.getId())).thenReturn(house);
        when(userHelper.getUserOrThrow(targetUser.getId())).thenReturn(targetUser);
        when(houseHelper.getHouseMember(house, user.getId())).thenReturn(member);

        doThrow(new ForbiddenOperationException("Kullanıcının bu işlem için yetkisi bulunmamaktadır!")).
                when(housePolicy).
                validateChangeMemberRole(house, targetUser.getId(), member);

        assertThrows(ForbiddenOperationException.class, () -> {
            houseManager.changeMemberRole(house.getId(), targetUser.getId(), changeMemberRoleDto, user.getId());
        });

        verifyNoInteractions(userMapper);
    }

    private User createUser(Long id){
        User user = new User();
        user.setId(id);
        return user;
    }

    private House createHouse(Long id){
        House house = new House();
        house.setId(id);

        return house;
    }
}