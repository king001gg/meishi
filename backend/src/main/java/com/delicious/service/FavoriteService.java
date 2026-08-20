package com.delicious.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.delicious.entity.Favorite;

public interface FavoriteService extends IService<Favorite> {

    /** 收藏/取消收藏(存在则删, 不存在则增), 返回当前收藏状态 */
    boolean toggle(Long userId, Long recipeId);

    /** 是否已收藏 */
    boolean isFavorited(Long userId, Long recipeId);

    /** 我的收藏列表 */
    Page<Favorite> getMyFavorites(Long userId, Integer page, Integer size);
}
