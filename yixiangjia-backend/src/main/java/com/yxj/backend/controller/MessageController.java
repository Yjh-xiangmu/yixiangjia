package com.yxj.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yxj.backend.common.Result;
import com.yxj.backend.entity.Message;
import com.yxj.backend.entity.User;
import com.yxj.backend.mapper.MessageMapper;
import com.yxj.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private UserService userService;

    /**
     * 发送消息（文字或图片）
     */
    @PostMapping("/send")
    public Result<String> sendMessage(@RequestBody Message message) {
        message.setIsRead(0);
        message.setCreateTime(new Date());
        messageMapper.insert(message);
        return Result.success("消息已发送");
    }

    /**
     * 获取两人之间的聊天记录
     */
    @GetMapping("/history")
    public Result<List<Message>> getHistory(@RequestParam Integer userId, @RequestParam Integer targetId) {
        QueryWrapper<Message> qw = new QueryWrapper<>();
        qw.and(w -> w.eq("sender_id", userId).eq("receiver_id", targetId))
          .or(w -> w.eq("sender_id", targetId).eq("receiver_id", userId));
        qw.orderByAsc("create_time");
        List<Message> list = messageMapper.selectList(qw);

        // 将 targetId 发给 userId 的未读消息标记为已读
        QueryWrapper<Message> updateQw = new QueryWrapper<>();
        updateQw.eq("sender_id", targetId).eq("receiver_id", userId).eq("is_read", 0);
        Message update = new Message();
        update.setIsRead(1);
        messageMapper.update(update, updateQw);

        return Result.success(list);
    }

    /**
     * 获取当前用户的会话列表（每个联系人最后一条消息）
     */
    @GetMapping("/sessions")
    public Result<List<Map<String, Object>>> getSessions(@RequestParam Integer userId) {
        // 查找所有与该用户有关的消息
        QueryWrapper<Message> qw = new QueryWrapper<>();
        qw.eq("sender_id", userId).or().eq("receiver_id", userId);
        qw.orderByDesc("create_time");
        List<Message> allMessages = messageMapper.selectList(qw);

        // 按联系人去重，保留最新一条
        Map<Integer, Message> latestMap = new LinkedHashMap<>();
        for (Message msg : allMessages) {
            int contactId = msg.getSenderId().equals(userId) ? msg.getReceiverId() : msg.getSenderId();
            if (!latestMap.containsKey(contactId)) {
                latestMap.put(contactId, msg);
            }
        }

        // 附带联系人信息
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Integer, Message> entry : latestMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            User contact = userService.getById(entry.getKey());
            item.put("contactId", entry.getKey());
            item.put("contactName", contact != null ? contact.getUsername() : "未知用户");
            item.put("lastMessage", entry.getValue());

            // 统计未读数量
            QueryWrapper<Message> unreadQw = new QueryWrapper<>();
            unreadQw.eq("sender_id", entry.getKey()).eq("receiver_id", userId).eq("is_read", 0);
            item.put("unreadCount", messageMapper.selectCount(unreadQw));

            result.add(item);
        }
        return Result.success(result);
    }

    /**
     * 获取当前用户的未读消息总数
     */
    @GetMapping("/unreadCount")
    public Result<Long> getUnreadCount(@RequestParam Integer userId) {
        QueryWrapper<Message> qw = new QueryWrapper<>();
        qw.eq("receiver_id", userId).eq("is_read", 0);
        return Result.success(messageMapper.selectCount(qw));
    }
}
