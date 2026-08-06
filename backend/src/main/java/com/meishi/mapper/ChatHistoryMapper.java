package com.meishi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meishi.entity.ChatHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 聊天历史 Mapper
 */
@Mapper
public interface ChatHistoryMapper extends BaseMapper<ChatHistory> {
}
