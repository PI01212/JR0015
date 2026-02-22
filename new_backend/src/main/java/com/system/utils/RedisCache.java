package com.system.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@SuppressWarnings(value = { "unchecked", "rawtypes" })
@Component
public class RedisCache
{
    @Autowired
    public RedisTemplate redisTemplate;

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key 缓存的键值
     * @param value 缓存的值
     */
    public <T> void setCacheObject(final String key, final T value)
    {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key 缓存的键值
     * @param value 缓存的值
     * @param timeout 时间
     * @param timeUnit 时间颗粒度
     */
    public <T> void setCacheObject(final String key, final T value, final Integer timeout, final TimeUnit timeUnit)
    {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    /**
     * 获得缓存的基本对象列表（返回Set类型）
     *
     * @param pattern 字符串前缀
     * @return 对象列表的Set
     */
    public Set<String> keysSet(final String pattern)
    {
        Collection<String> keys = redisTemplate.keys(pattern);
        if (keys == null) {
            return new HashSet<>();
        }
        return new HashSet<>(keys);
    }
    /**
     * 设置有效时间
     *
     * @param key Redis键
     * @param timeout 超时时间
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout)
    {
        return expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 设置有效时间
     *
     * @param key Redis键
     * @param timeout 超时时间
     * @param unit 时间单位
     * @return true=设置成功；false=设置失败
     */
    public boolean expire(final String key, final long timeout, final TimeUnit unit)
    {
        return redisTemplate.expire(key, timeout, unit);
    }

    /**
     * 获得缓存的基本对象。
     *
     * @param key 缓存键值
     * @return 缓存键值对应的数据
     */
    public <T> T getCacheObject(final String key)
    {
        ValueOperations<String, T> operation = redisTemplate.opsForValue();
        return operation.get(key);
    }

    /**
     * 删除单个对象
     *
     * @param key
     */
    public boolean deleteObject(final String key)
    {
        return redisTemplate.delete(key);
    }

    /**
     * 删除集合对象
     *
     * @param collection 多个对象
     * @return
     */
    public long deleteObject(final Collection collection)
    {
        return redisTemplate.delete(collection);
    }

    /**
     * 缓存List数据
     *
     * @param key 缓存的键值
     * @param dataList 待缓存的List数据
     * @return 缓存的对象
     */
    public <T> long setCacheList(final String key, final List<T> dataList)
    {
        Long count = redisTemplate.opsForList().rightPushAll(key, dataList);
        return count == null ? 0 : count;
    }

    /**
     * 获得缓存的list对象
     *
     * @param key 缓存的键值
     * @return 缓存键值对应的数据
     */
    public <T> List<T> getCacheList(final String key)
    {
        return redisTemplate.opsForList().range(key, 0, -1);
    }

    /**
     * 缓存Set
     *
     * @param key 缓存键值
     * @param dataSet 缓存的数据
     * @return 缓存数据的对象
     */
    public <T> BoundSetOperations<String, T> setCacheSet(final String key, final Set<T> dataSet)
    {
        BoundSetOperations<String, T> setOperation = redisTemplate.boundSetOps(key);
        Iterator<T> it = dataSet.iterator();
        while (it.hasNext())
        {
            setOperation.add(it.next());
        }
        return setOperation;
    }

    /**
     * 获得缓存的set
     *
     * @param key
     * @return
     */
    public <T> Set<T> getCacheSet(final String key)
    {
        return redisTemplate.opsForSet().members(key);
    }

    /**
     * 缓存Map
     *
     * @param key
     * @param dataMap
     */
    public <T> void setCacheMap(final String key, final Map<String, T> dataMap)
    {
        if (dataMap != null) {
            redisTemplate.opsForHash().putAll(key, dataMap);
        }
    }

    /**
     * 获得缓存的Map
     *
     * @param key
     * @return
     */
    public <T> Map<String, T> getCacheMap(final String key)
    {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 往Hash中存入数据
     *
     * @param key Redis键
     * @param hKey Hash键
     * @param value 值
     */
    public <T> void setCacheMapValue(final String key, final String hKey, final T value)
    {
        redisTemplate.opsForHash().put(key, hKey, value);
    }

    /**
     * 获取Hash中的数据
     *
     * @param key Redis键
     * @param hKey Hash键
     * @return Hash中的对象
     */
    public <T> T getCacheMapValue(final String key, final String hKey)
    {
        HashOperations<String, String, T> opsForHash = redisTemplate.opsForHash();
        return opsForHash.get(key, hKey);
    }

    /**
     * 删除Hash中的数据
     *
     * @param key
     * @param hkey
     */
    public void delCacheMapValue(final String key, final String hkey)
    {
        HashOperations hashOperations = redisTemplate.opsForHash();
        hashOperations.delete(key, hkey);
    }

    /**
     * 获取多个Hash中的数据
     *
     * @param key Redis键
     * @param hKeys Hash键集合
     * @return Hash对象集合
     */
    public <T> List<T> getMultiCacheMapValue(final String key, final Collection<Object> hKeys)
    {
        return redisTemplate.opsForHash().multiGet(key, hKeys);
    }

    /**
     * 获得缓存的基本对象列表
     *
     * @param pattern 字符串前缀
     * @return 对象列表
     */
    public Collection<String> keys(final String pattern)
    {
        return redisTemplate.keys(pattern);
    }
    // ==================== 标签相关方法 ====================

    /**
     * 添加商品标签
     * @param goodsId 商品ID
     * @param tags 标签列表
     */
    public void addGoodsTags(Long goodsId, List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return;
        }

        // 存储商品对应的标签集合
        String goodsTagsKey = "goods:tags:" + goodsId;
        SetOperations<String, String> setOps = redisTemplate.opsForSet();
        String[] tagArray = tags.toArray(new String[0]);
        setOps.add(goodsTagsKey, tagArray);

        // 为每个标签创建反向索引
        for (String tag : tags) {
            String tagGoodsKey = "tag:goods:" + tag;
            setOps.add(tagGoodsKey, goodsId.toString());
        }
    }

    /**
     * 移除商品标签
     * @param goodsId 商品ID
     * @param tags 要移除的标签列表
     */
    public void removeGoodsTags(Long goodsId, List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return;
        }

        // 从商品标签集合中移除
        String goodsTagsKey = "goods:tags:" + goodsId;
        SetOperations<String, String> setOps = redisTemplate.opsForSet();
        setOps.remove(goodsTagsKey, tags.toArray());

        // 从标签反向索引中移除
        for (String tag : tags) {
            String tagGoodsKey = "tag:goods:" + tag;
            setOps.remove(tagGoodsKey, goodsId.toString());
        }
    }

    /**
     * 获取商品的所有标签
     * @param goodsId 商品ID
     * @return 标签集合
     */
    public Set<String> getGoodsTags(Long goodsId) {
        String goodsTagsKey = "goods:tags:" + goodsId;
        return redisTemplate.opsForSet().members(goodsTagsKey);
    }

    /**
     * 根据标签查询商品ID集合
     * @param tags 标签列表
     * @param operator 操作符：AND(交集) 或 OR(并集)
     * @return 商品ID集合
     */
    public Set<Long> getGoodsIdsByTags(List<String> tags, String operator) {
        if (tags == null || tags.isEmpty()) {
            return new HashSet<>();
        }

        SetOperations<String, String> setOps = redisTemplate.opsForSet();

        // 构建标签对应的key
        List<String> keys = tags.stream()
                .map(tag -> "tag:goods:" + tag)
                .collect(Collectors.toList());

        // 根据操作符进行集合运算
        if ("AND".equalsIgnoreCase(operator)) {
            // 求交集：同时包含所有标签的商品
            Set<String> intersectIds = setOps.intersect(keys);
            return convertStringSetToLongSet(intersectIds);
        } else {
            // 求并集：包含任一标签的商品
            Set<String> unionIds = setOps.union(keys);
            return convertStringSetToLongSet(unionIds);
        }
    }

    /**
     * 将字符串集合转换为Long集合
     * @param stringSet 字符串集合
     * @return Long集合
     */
    private Set<Long> convertStringSetToLongSet(Set<String> stringSet) {
        if (stringSet == null || stringSet.isEmpty()) {
            return new HashSet<>();
        }

        Set<Long> result = new HashSet<>();
        for (String idStr : stringSet) {
            try {
                result.add(Long.parseLong(idStr));
            } catch (NumberFormatException e) {
                // 忽略非数字ID
                continue;
            }
        }
        return result;
    }

    /**
     * 更新商品的所有标签
     * @param goodsId 商品ID
     * @param newTags 新的标签列表
     */
    public void updateGoodsTags(Long goodsId, List<String> newTags) {
        // 1. 获取原来的标签
        Set<String> oldTags = getGoodsTags(goodsId);
        if (oldTags == null) {
            oldTags = new HashSet<>();
        }

        // 2. 计算需要删除和新增的标签
        Set<String> toRemove = new HashSet<>(oldTags);
        toRemove.removeAll(newTags);

        Set<String> toAdd = new HashSet<>(newTags);
        toAdd.removeAll(oldTags);

        // 3. 更新Redis
        if (!toRemove.isEmpty()) {
            removeGoodsTags(goodsId, new ArrayList<>(toRemove));
        }
        if (!toAdd.isEmpty()) {
            addGoodsTags(goodsId, new ArrayList<>(toAdd));
        }
    }

    /**
     * 删除商品的所有标签缓存
     * @param goodsId 商品ID
     */
    public void deleteGoodsTags(Long goodsId) {
        // 获取商品的所有标签
        Set<String> tags = getGoodsTags(goodsId);
        if (tags == null) {
            tags = new HashSet<>();
        }

        // 删除商品标签集合
        String goodsTagsKey = "goods:tags:" + goodsId;
        redisTemplate.delete(goodsTagsKey);

        // 从标签反向索引中移除商品ID
        SetOperations<String, String> setOps = redisTemplate.opsForSet();
        for (String tag : tags) {
            String tagGoodsKey = "tag:goods:" + tag;
            setOps.remove(tagGoodsKey, goodsId.toString());
        }
    }

    /**
     * 检查商品是否包含指定标签
     * @param goodsId 商品ID
     * @param tag 标签
     * @return 是否包含
     */
    public boolean hasTag(Long goodsId, String tag) {
        String goodsTagsKey = "goods:tags:" + goodsId;
        SetOperations<String, String> setOps = redisTemplate.opsForSet();
        Boolean result = setOps.isMember(goodsTagsKey, tag);
        return result != null && result;
    }

    /**
     * 添加单个元素到Set集合
     * @param key Redis键
     * @param value 值
     */
    public void setCacheSetValue(String key, String value) {
        SetOperations<String, String> setOps = redisTemplate.opsForSet();
        setOps.add(key, value);
    }

    /**
     * 缓存Set集合（覆盖原有数据）
     *
     * @param key 缓存键值
     * @param dataSet 缓存的数据
     */
    public void setCacheSetData(final String key, final Set<String> dataSet) {
        // 先删除原有的key
        deleteObject(key);

        // 如果数据集不为空，添加新数据
        if (dataSet != null && !dataSet.isEmpty()) {
            SetOperations<String, String> setOps = redisTemplate.opsForSet();
            String[] values = dataSet.toArray(new String[0]);
            setOps.add(key, values);
        }
    }
}