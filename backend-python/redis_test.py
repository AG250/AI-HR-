import asyncio
import os
from ai_interviewer.services.redis_cache import RedisCache  # 替换为你的文件名

redis_cache = RedisCache()

async def test_redis_service():
    print("=== 开始 Redis 分布式缓存测试 ===\n")

    # 1. 测试连接与基础设置
    print("[测试 1] 基础 Set 操作...")
    success = await redis_cache.set("user:123", {"name": "Alice", "role": "admin"}, ttl=30)
    if success:
        print("✅ Set 成功")
    
    # 2. 测试获取数据
    print("\n[测试 2] 基础 Get 操作...")
    user_data = await redis_cache.get("user:123")
    print(f"读取到的数据: {user_data}")
    if user_data and user_data.get("name") == "Alice":
        print("✅ Get 成功")

    # 3. 测试自动 Hash Key (处理超长 Key)
    print("\n[测试 3] 超长 Key 自动 Hash 功能...")
    long_key = "this_is_a_very_long_key_that_exceeds_sixty_four_characters_to_trigger_hashing_mechanism"
    await redis_cache.set(long_key, "long_key_value")
    
    # 验证是否能通过原 key 取回
    val = await redis_cache.get(long_key)
    print(f"超长 Key 取值结果: {val}")
    # 手动查看生成的 full_key 结构（仅调试）
    full_key = redis_cache._build_full_key(long_key)
    print(f"实际存储的 Full Key: {full_key}")
    if "hash:" in full_key:
        print("✅ Hash 机制触发成功")

    # 4. 测试防缓存穿透 (空值缓存)
    print("\n[测试 4] 防缓存穿透 (缓存 None)...")
    await redis_cache.set("non_existent_id", None)
    exists = await redis_cache.exists("non_existent_id")
    val_none = await redis_cache.get("non_existent_id")
    print(f"Key 是否存在: {exists}, 获取到的值: {val_none}")
    if exists and val_none is None:
        print("✅ 空值缓存成功 (防穿透有效)")

    # 5. 测试删除
    print("\n[测试 5] 删除操作...")
    await redis_cache.delete("user:123")
    exists_after_del = await redis_cache.exists("user:123")
    print(f"删除后是否存在: {exists_after_del}")
    if not exists_after_del:
        print("✅ 删除成功")

    # 关闭连接
    await redis_cache.close()
    print("\n=== 测试结束 ===")

if __name__ == "__main__":
    # 设置环境变量（可选，如果在本地运行且不是默认端口）
    # os.environ["REDIS_URL"] = "redis://localhost:6379/0"
    
    try:
        asyncio.run(test_redis_service())
    except KeyboardInterrupt:
        pass