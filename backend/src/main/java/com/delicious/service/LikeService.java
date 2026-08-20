package com.delicious.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.delicious.entity.Like;

public interface LikeService extends IService<Like> {

    /** 点赞/取消点赞 */
    boolean toggle(Long userId, Long recipeId);

    /** 是否已点赞 */
    boolean isLiked(Long userId, Long recipeId);

    /** 菜谱点赞数 */
    Long getLikeCount(Long recipeId);

    /** 我的点赞列表 */
    Page<Like> getMyLikes(Long userId, Integer page, Integer size);
}
