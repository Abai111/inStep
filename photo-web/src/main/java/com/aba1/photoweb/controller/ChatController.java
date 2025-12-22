package com.aba1.photoweb.controller;

import com.aba1.entity.config.AppConfig;
import com.aba1.entity.constants.Constants;
import com.aba1.entity.dto.MessageDto;
import com.aba1.entity.enums.ChatMessageTypeEnum;
import com.aba1.entity.enums.DateTimePatternEnum;
import com.aba1.entity.enums.ReadStatusEnum;
import com.aba1.entity.po.*;
import com.aba1.entity.query.ChatMessageQuery;
import com.aba1.entity.query.ChatSessionQuery;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.photoweb.websocket.message.MessageHandler;
import com.aba1.service.*;
import com.aba1.utils.DateUtil;
import com.aba1.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * 聊天控制器
 */
@Slf4j
@RestController
@RequestMapping("/chat")
public class ChatController extends ABaseController {

    @Resource
    private MessageHandler messageHandler;

    @Resource
    private ChatMessageService chatMessageService;

    @Resource
    private ChatSessionService chatSessionService;

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private OrderInfoService orderInfoService;

    @Resource
    private WantedInfoService wantedInfoService;

    @Resource
    private AppConfig appConfig;

    /**
     * 发送文本消息
     */
    @RequestMapping("/sendMessage")
    @Transactional
    public ResponseVO sendMessage(@RequestParam("receiverId") @NotEmpty Integer receiverId,
                                  @RequestParam("content") String content,
                                  @RequestParam(value = "wantedInfoId", required = false) Integer wantedInfoId) {
        Integer senderId = getTokenUserInfoDto().getUserId();

        // 获取或创建会话
        Integer sessionId = getOrCreateSession(senderId, receiverId, wantedInfoId);

        // 创建消息对象
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSessionId(sessionId);
        chatMessage.setSenderId(senderId);
        chatMessage.setReceiverId(receiverId);
        chatMessage.setContentType(ChatMessageTypeEnum.TEXT.getType());
        chatMessage.setContent(content);
        chatMessage.setSendTime(new Date());
        chatMessage.setReadStatus(ReadStatusEnum.UNREAD.getValue());
        chatMessage.setMessageStatus(1);

        // 保存消息到数据库
        chatMessageService.add(chatMessage);

        // 更新会话的最后消息信息
        updateSessionLastMessage(sessionId, chatMessage.getMessageId(), senderId, receiverId);

        // 转换为MessageDto并发送
        MessageDto messageDto = convertToMessageDto(chatMessage);
        messageHandler.sendMessage(messageDto);

        return getSuccessResponseVO(messageDto);
    }

    /**
     * 上传聊天图片
     */
    @RequestMapping("/uploadImage")
    public ResponseVO uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return getServerErrorResponseVO(null);
        }

        // 验证文件类型（只允许图片）
        String fileName = file.getOriginalFilename();
        if (fileName == null || !isImageFile(fileName)) {
            return getServerErrorResponseVO(null);
        }

        // 保存文件
        String filePath = saveChatImage(file);
        long fileSize = file.getSize();

        // 返回文件信息
        MessageDto messageDto = new MessageDto();
        messageDto.setFileUrl(filePath);
        messageDto.setFileName(fileName);
        messageDto.setFileSize((int) fileSize);
        messageDto.setContentType(ChatMessageTypeEnum.IMAGE.getType());

        return getSuccessResponseVO(messageDto);
    }

    /**
     * 发送图片消息
     */
    @RequestMapping("/sendImage")
    @Transactional
    public ResponseVO sendImage(@RequestParam("receiverId") @NotEmpty Integer receiverId,
                                @RequestParam("fileUrl") @NotEmpty String fileUrl,
                                @RequestParam(value = "content", required = false) String content,
                                @RequestParam("fileName") String fileName,
                                @RequestParam("fileSize") Integer fileSize,
                                @RequestParam(value = "wantedInfoId", required = false) Integer wantedInfoId) {
        Integer senderId = getTokenUserInfoDto().getUserId();

        // 获取或创建会话
        Integer sessionId = getOrCreateSession(senderId, receiverId, wantedInfoId);

        // 创建消息对象
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSessionId(sessionId);
        chatMessage.setSenderId(senderId);
        chatMessage.setReceiverId(receiverId);
        chatMessage.setContentType(ChatMessageTypeEnum.IMAGE.getType());
        chatMessage.setContent(content);
        chatMessage.setFileUrl(fileUrl);
        chatMessage.setFileName(fileName);
        chatMessage.setFileSize(fileSize);
        chatMessage.setSendTime(new Date());
        chatMessage.setReadStatus(ReadStatusEnum.UNREAD.getValue());
        chatMessage.setMessageStatus(1);

        // 保存消息到数据库
        chatMessageService.add(chatMessage);

        // 更新会话的最后消息信息
        updateSessionLastMessage(sessionId, chatMessage.getMessageId(), senderId, receiverId);

        // 转换为MessageDto并发送
        MessageDto messageDto = convertToMessageDto(chatMessage);
        messageHandler.sendMessage(messageDto);

        return getSuccessResponseVO(messageDto);
    }

    /**
     * 查询历史消息
     */
    @RequestMapping("/getHistoryMessages")
    public ResponseVO getHistoryMessages(@RequestParam("sessionId") Integer sessionId,
                                         @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                         @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize) {
        Integer userId = getTokenUserInfoDto().getUserId();

        // 验证会话是否属于当前用户
        ChatSession session = chatSessionService.getChatSessionBySessionId(sessionId);
        if (session == null || (!session.getUser1Id().equals(userId) && !session.getUser2Id().equals(userId))) {
            return getServerErrorResponseVO("会话不存在或无权限");
        }

        ChatMessageQuery query = new ChatMessageQuery();
        query.setSessionId(sessionId);
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);
        query.setOrderBy("send_time desc");

        PaginationResultVO<ChatMessage> result = chatMessageService.findListByPage(query);

        return getSuccessResponseVO(result);
    }

    /**
     * 获取会话列表
     */
    @RequestMapping("/getSessionList")
    public ResponseVO getSessionList(@RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                     @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize) {
        Integer userId = getTokenUserInfoDto().getUserId();

        ChatSessionQuery query = new ChatSessionQuery();
        // 查询用户1或用户2是当前用户的会话
        query.setUser1Id(userId);
        query.setOrderBy("last_message_time desc");
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);

        List<ChatSession> list1 = chatSessionService.findListByParam(query);

        ChatSessionQuery query2 = new ChatSessionQuery();
        query2.setUser2Id(userId);
        query2.setOrderBy("last_message_time desc");
        List<ChatSession> list2 = chatSessionService.findListByParam(query2);

        // 合并两个列表（这里简化处理，实际应该合并并排序）
        list1.addAll(list2);

        // 为每个会话补充对方用户的昵称、头像和最后一条消息内容
        for (ChatSession session : list1) {
            if (session == null) {
                continue;
            }
            Integer otherUserId = null;
            if (userId.equals(session.getUser1Id())) {
                otherUserId = session.getUser2Id();
            } else if (userId.equals(session.getUser2Id())) {
                otherUserId = session.getUser1Id();
            }
            session.setOtherUserId(otherUserId);
            if (otherUserId != null) {
                UserInfo otherUser = userInfoService.getUserInfoByUserId(otherUserId);
                if (otherUser != null) {
                    session.setOtherNickName(otherUser.getNickName());
                    session.setOtherAvatar(otherUser.getAvatar());
                }
            }

            // 填充最后一条消息的内容
            if (session.getLastMessageId() != null) {
                ChatMessage lastMessage = chatMessageService.getChatMessageByMessageId(session.getLastMessageId());
                if (lastMessage != null) {
                    String content = lastMessage.getContent();
                    // 如果是图片消息，显示 "[图片]"
                    if (ChatMessageTypeEnum.IMAGE.getType().equals(lastMessage.getContentType())) {
                        content = "[图片]";
                    } else if (ChatMessageTypeEnum.COOPERATION_INVITE.getType().equals(lastMessage.getContentType())) {
                        content = "[合作邀请]";
                    } else if (ChatMessageTypeEnum.COOPERATION_CONFIRM.getType().equals(lastMessage.getContentType())) {
                        content = "[合作确认]";
                    }
                    session.setLastMessageContent(content);
                }
            }
        }

        return getSuccessResponseVO(list1);
    }

    /**
     * 标记消息为已读
     */
    @RequestMapping("/markAsRead")
    @Transactional
    public ResponseVO markAsRead(@RequestParam("sessionId") Integer sessionId) {
        Integer userId = getTokenUserInfoDto().getUserId();

        // 验证会话是否属于当前用户
        ChatSession session = chatSessionService.getChatSessionBySessionId(sessionId);
        if (session == null || (!session.getUser1Id().equals(userId) && !session.getUser2Id().equals(userId))) {
            return getServerErrorResponseVO("会话不存在或无权限");
        }

        // 更新未读消息为已读
        ChatMessageQuery query = new ChatMessageQuery();
        query.setSessionId(sessionId);
        query.setReceiverId(userId);
        query.setReadStatus(ReadStatusEnum.UNREAD.getValue());

        List<ChatMessage> unreadMessages = chatMessageService.findListByParam(query);
        Date readTime = new Date();
        for (ChatMessage message : unreadMessages) {
            message.setReadStatus(ReadStatusEnum.READ.getValue());
            message.setReadTime(readTime);
            chatMessageService.updateChatMessageByMessageId(message, message.getMessageId());
        }

        // 更新会话的未读消息数
        ChatSession updateSession = new ChatSession();
        if (session.getUser1Id().equals(userId)) {
            updateSession.setUnreadCount1(0);
        } else {
            updateSession.setUnreadCount2(0);
        }
        chatSessionService.updateChatSessionBySessionId(updateSession, sessionId);

        return getSuccessResponseVO(null);
    }

    /**
     * 发送合作邀请消息（招募发布者发送给响应者）
     */
    @RequestMapping("/sendCooperationInvite")
    @Transactional
    public ResponseVO sendCooperationInvite(@RequestParam("receiverId") Integer receiverId,
                                            @RequestParam("wantedId") Integer wantedId) {
        Integer senderId = getTokenUserInfoDto().getUserId();

        // 验证招募信息是否存在且属于当前用户
        WantedInfo wantedInfo = wantedInfoService.getWantedInfoByWantedId(wantedId);
        if (wantedInfo == null) {
            return getServerErrorResponseVO("招募信息不存在");
        }
        if (!wantedInfo.getUserId().equals(senderId)) {
            return getServerErrorResponseVO("只有招募发布者才能发起合作邀请");
        }

        // 检查是否已存在订单（防止重复发起合作）
        com.aba1.entity.query.OrderInfoQuery query = new com.aba1.entity.query.OrderInfoQuery();
        query.setPostId(senderId);
        query.setReceiverId(receiverId);
        query.setWantedId(wantedId);

        List<OrderInfo> existingOrders = orderInfoService.findListByParam(query);
        if (existingOrders != null && !existingOrders.isEmpty()) {
            return getServerErrorResponseVO("已经与该用户建立合作，无需重复发起");
        }

        // 获取或创建会话
        Integer sessionId = getOrCreateSession(senderId, receiverId, wantedId);

        // 创建合作邀请消息
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSessionId(sessionId);
        chatMessage.setSenderId(senderId);
        chatMessage.setReceiverId(receiverId);
        chatMessage.setContentType(ChatMessageTypeEnum.COOPERATION_INVITE.getType());
        chatMessage.setContent("我想要与你建立合作，您是否同意？");
        chatMessage.setSendTime(new Date());
        chatMessage.setReadStatus(ReadStatusEnum.UNREAD.getValue());
        chatMessage.setMessageStatus(1);

        // 保存消息到数据库
        chatMessageService.add(chatMessage);

        // 更新会话的最后消息信息
        updateSessionLastMessage(sessionId, chatMessage.getMessageId(), senderId, receiverId);

        // 转换为MessageDto并发送
        MessageDto messageDto = convertToMessageDto(chatMessage);
        messageDto.setWantedId(wantedId);
        messageHandler.sendMessage(messageDto);

        return getSuccessResponseVO(messageDto);
    }

    /**
     * 确认合作（响应者同意合作，生成订单）
     */
    @RequestMapping("/confirmCooperation")
    @Transactional
    public ResponseVO confirmCooperation(@RequestParam("receiverId") Integer receiverId,
                                         @RequestParam("wantedId") Integer wantedId) {
        Integer senderId = getTokenUserInfoDto().getUserId();

        // 验证招募信息是否存在
        WantedInfo wantedInfo = wantedInfoService.getWantedInfoByWantedId(wantedId);
        if (wantedInfo == null) {
            return getServerErrorResponseVO("招募信息不存在");
        }

        // receiverId应该是招募发布者
        if (!wantedInfo.getUserId().equals(receiverId)) {
            return getServerErrorResponseVO("参数错误");
        }

        // 检查是否已存在订单（防止重复同意合作）
        com.aba1.entity.query.OrderInfoQuery query = new com.aba1.entity.query.OrderInfoQuery();
        query.setPostId(receiverId);
        query.setReceiverId(senderId);
        query.setWantedId(wantedId);

        List<OrderInfo> existingOrders = orderInfoService.findListByParam(query);
        if (existingOrders != null && !existingOrders.isEmpty()) {
            return getServerErrorResponseVO("已经与该用户建立合作，无需重复确认");
        }

        // 获取或创建会话
        Integer sessionId = getOrCreateSession(senderId, receiverId, wantedId);

        // 创建订单
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setPostId(receiverId);  // 招募发布者（摄影师）
        orderInfo.setReceiverId(senderId);  // 响应者（模特，当前用户）
        orderInfo.setWantedId(wantedId);
        orderInfo.setOrderStatus(0);  // 待付款状态
        orderInfo.setCreateTime(new Date());
        orderInfoService.add(orderInfo);

        // 更新招募状态为已完成（招募完毕）
        WantedInfo updateWanted = new WantedInfo();
        updateWanted.setStatus(1);  // 1表示招募完毕
        wantedInfoService.updateWantedInfoByWantedId(updateWanted, wantedId);

        // 根据招募类型决定消息内容
        // needType: 0=需要模特（摄影发布，模特付款），1=需要摄影（模特发布，模特付款）
        String messageContent;
        if (wantedInfo.getNeedType() != null && wantedInfo.getNeedType() == 0) {
            // needType=0：摄影发布需要模特，模特同意后会自动跳转支付
            messageContent = "我已与你建立合作";
        } else {
            // needType=1：模特发布需要摄影，摄影同意后，模特需要点击"去支付"按钮
            messageContent = "我已接受合作，请你尽快支付订单";
        }

        // 创建合作确认消息
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSessionId(sessionId);
        chatMessage.setSenderId(senderId);
        chatMessage.setReceiverId(receiverId);
        chatMessage.setContentType(ChatMessageTypeEnum.COOPERATION_CONFIRM.getType());
        chatMessage.setContent(messageContent);
        chatMessage.setSendTime(new Date());
        chatMessage.setReadStatus(ReadStatusEnum.UNREAD.getValue());
        chatMessage.setMessageStatus(1);

        // 保存消息到数据库
        chatMessageService.add(chatMessage);

        // 更新会话的最后消息信息
        updateSessionLastMessage(sessionId, chatMessage.getMessageId(), senderId, receiverId);

        // 转换为MessageDto并发送
        MessageDto messageDto = convertToMessageDto(chatMessage);
        messageDto.setWantedId(wantedId);
        // 只在needType=1时附带orderId（模特发布需要摄影，摄影同意后模特需要支付）
        if (wantedInfo.getNeedType() != null && wantedInfo.getNeedType() == 1) {
            messageDto.setOrderId(orderInfo.getOrderId());
        }
        messageHandler.sendMessage(messageDto);

        // 返回给前端的数据
        MessageDto responseDto = convertToMessageDto(chatMessage);
        responseDto.setWantedId(wantedId);
        // 两种情况都需要返回orderId供前端使用
        responseDto.setOrderId(orderInfo.getOrderId());
        return getSuccessResponseVO(responseDto);
    }

    /**
     * 获取或创建会话
     */
    private Integer getOrCreateSession(Integer user1Id, Integer user2Id, Integer wantedInfoId) {
        // 确保user1Id < user2Id，保证会话的唯一性
        if (user1Id > user2Id) {
            int temp = user1Id;
            user1Id = user2Id;
            user2Id = temp;
        }

        ChatSession session = chatSessionService.getChatSessionBySessionKey(user1Id, user2Id, wantedInfoId);
        if (session == null) {
            // 创建新会话
            session = new ChatSession();
            session.setUser1Id(user1Id);
            session.setUser2Id(user2Id);
            session.setWantedInfoId(wantedInfoId);
            session.setUnreadCount1(0);
            session.setUnreadCount2(0);
            session.setCreateTime(new Date());
            session.setUpdateTime(new Date());
            chatSessionService.add(session);
            // 注意：需要重新查询获取sessionId
            session = chatSessionService.getChatSessionBySessionKey(user1Id, user2Id, wantedInfoId);
        }

        return session.getSessionId();
    }

    /**
     * 更新会话的最后消息信息
     */
    private void updateSessionLastMessage(Integer sessionId, Integer messageId, Integer senderId, Integer receiverId) {
        ChatSession session = chatSessionService.getChatSessionBySessionId(sessionId);
        if (session == null) {
            return;
        }

        ChatSession updateSession = new ChatSession();
        updateSession.setLastMessageId(messageId);
        updateSession.setLastMessageTime(new Date());

        // 更新未读消息数
        if (session.getUser1Id().equals(receiverId)) {
            updateSession.setUnreadCount1(session.getUnreadCount1() + 1);
        } else if (session.getUser2Id().equals(receiverId)) {
            updateSession.setUnreadCount2(session.getUnreadCount2() + 1);
        }

        chatSessionService.updateChatSessionBySessionId(updateSession, sessionId);
    }

    /**
     * 转换ChatMessage为MessageDto
     */
    private MessageDto convertToMessageDto(ChatMessage chatMessage) {
        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(chatMessage.getMessageId());
        messageDto.setSessionId(chatMessage.getSessionId());
        messageDto.setSenderId(chatMessage.getSenderId());
        messageDto.setReceiverId(chatMessage.getReceiverId());
        messageDto.setContentType(chatMessage.getContentType());
        messageDto.setContent(chatMessage.getContent());
        messageDto.setFileUrl(chatMessage.getFileUrl());
        messageDto.setFileName(chatMessage.getFileName());
        messageDto.setFileSize(chatMessage.getFileSize());
        messageDto.setSendTime(chatMessage.getSendTime());
        messageDto.setReadStatus(chatMessage.getReadStatus());
        messageDto.setReadTime(chatMessage.getReadTime());
        messageDto.setMessageStatus(chatMessage.getMessageStatus());
        return messageDto;
    }

    /**
     * 保存聊天图片
     */
    private String saveChatImage(MultipartFile file) throws IOException {
        String month = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMM.getPattern());
        String folder = appConfig.getProjectFolder() + Constants.FILE_FOLDER + Constants.FILE_IMAGE_CHAT + month;
        File folderFile = new File(folder);
        if (!folderFile.exists()) {
            folderFile.mkdirs();
        }
        String fileName = file.getOriginalFilename();
        String fileSuffix = fileName.substring(fileName.lastIndexOf("."));
        String realFileName = StringTools.getRandomString(Constants.LENGTH_30) + fileSuffix;
        String filePath = folder + "/" + realFileName;
        file.transferTo(new File(filePath));
        return Constants.FILE_IMAGE_CHAT + month + "/" + realFileName;
    }

    /**
     * 判断是否为图片文件
     */
    private boolean isImageFile(String fileName) {
        if (StringTools.isEmpty(fileName)) {
            return false;
        }
        String lowerFileName = fileName.toLowerCase();
        return lowerFileName.endsWith(".jpg") || lowerFileName.endsWith(".jpeg")
                || lowerFileName.endsWith(".png") || lowerFileName.endsWith(".gif")
                || lowerFileName.endsWith(".bmp") || lowerFileName.endsWith(".webp");
    }
}