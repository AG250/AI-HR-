"""
Redis 分布式缓存服务

提供统一的 Redis 缓存接口，支持：
- 自动 hash key（避免超长 key）
- TTL 支持
- 防缓存穿透（空值缓存）
- 连接池管理
"""
import os
import hashlib
import json
from typing import Optional, Any
import asyncio
from dotenv import load_dotenv

load_dotenv()

class RedisCache:
    """
    Redis 分布式缓存类
    
    功能：
    - get/set/delete 操作
    - 自动 hash key（避免超长 key）
    - 支持 TTL
    - 防缓存穿透（空值缓存）
    """
    
    def __init__(self):
        """初始化 Redis 连接"""
        self._client = None
        self._initialized = False
        self._key_prefix = "ai_interview:python:rag:"
        self._default_ttl = 600
        self._null_value = "__NULL__"
    
    def _init_connection(self):
        """初始化 Redis 连接（延迟加载）"""
        if self._initialized:
            return
        
        try:
            import redis.asyncio as redis
            
            redis_url = os.getenv("REDIS_URL", "redis://localhost:6379/0")
            redis_password = os.getenv("REDIS_PASSWORD")
            print(f"[RedisCache] 正在连接 Redis: {redis_url}")
            
            self._client = redis.from_url(
                redis_url,
                password=redis_password,
                encoding="utf-8",
                decode_responses=True,
                socket_connect_timeout=5,
                socket_timeout=5,
                retry_on_timeout=True
            )
            
            self._initialized = True
            print("[RedisCache] Redis 连接初始化完成")
            
        except ImportError as e:
            print(f"[RedisCache] 导入 redis 模块失败: {e}")
            print("[RedisCache] Warning: redis 未安装，缓存功能将降级为本地内存缓存")
            self._local_cache = {}
            self._initialized = True
        except Exception as e:
            print(f"[RedisCache] Redis 连接失败: {e}，降级为本地内存缓存")
            self._local_cache = {}
            self._initialized = True
    
    def _hash_key(self, key: str) -> str:
        """
        对 key 进行 hash，避免超长 key
        
        Args:
            key: 原始 key
        
        Returns:
            str: hash 后的 key
        """
        if len(key) < 64:
            return key
        
        hash_obj = hashlib.sha256(key.encode('utf-8'))
        return f"hash:{hash_obj.hexdigest()[:16]}"
    
    def _build_full_key(self, key: str) -> str:
        """
        构建完整的 key（带前缀）
        
        Args:
            key: 原始 key
        
        Returns:
            str: 完整的 key
        """
        hashed_key = self._hash_key(key)
        return f"{self._key_prefix}{hashed_key}"
    
    async def get(self, key: str) -> Optional[Any]:
        """
        获取缓存值
        
        Args:
            key: 缓存 key
        
        Returns:
            缓存值，如果不存在或为空值则返回 None
        """
        self._init_connection()
        
        # full_key = self._build_full_key(key)
        
        if hasattr(self, '_local_cache'):
            return self._local_cache.get(key)
        
        try:
            value = await self._client.get(key)
            
            if value is None:
                return None
            
            if value == self._null_value:
                return None
            
            try:
                return json.loads(value)
            except json.JSONDecodeError:
                return value
                
        except Exception as e:
            print(f"[RedisCache] get 失败: {e}")
            return None
    
    async def set(
        self,
        key: str,
        value: Any,
        ttl: Optional[int] = None
    ) -> bool:
        """
        设置缓存值
        
        Args:
            key: 缓存 key
            value: 缓存值
            ttl: 过期时间（秒），默认使用 default_ttl
        
        Returns:
            bool: 是否成功
        """
        self._init_connection()
        
        # full_key = self._build_full_key(key)
        ttl = ttl if ttl is not None else self._default_ttl
        
        if hasattr(self, '_local_cache'):
            self._local_cache[key] = value      
            return True
        
        try:
            if value is None:
                serialized_value = self._null_value
            else:
                try:
                    serialized_value = json.dumps(value, ensure_ascii=False)
                except (TypeError, ValueError):
                    serialized_value = str(value)
            
            await self._client.setex(key, ttl, serialized_value)
            return True
            
        except Exception as e:
            print(f"[RedisCache] set 失败: {e}")
            return False
    
    async def delete(self, key: str) -> bool:
        """
        删除缓存值
        
        Args:
            key: 缓存 key
        
        Returns:
            bool: 是否成功
        """
        self._init_connection()
        
        # full_key = self._build_full_key(key)
        
        if hasattr(self, '_local_cache'):
            if key in self._local_cache:
                del self._local_cache[key]
            return True
        
        try:
            await self._client.delete(key)
            return True
            
        except Exception as e:
            print(f"[RedisCache] delete 失败: {e}")
            return False
    
    async def exists(self, key: str) -> bool:
        """
        检查 key 是否存在
        
        Args:
            key: 缓存 key
        
        Returns:
            bool: 是否存在
        """
        self._init_connection()
        
        # full_key = self._build_full_key(key)
        
        if hasattr(self, '_local_cache'):
            return key in self._local_cache
        
        try:
            result = await self._client.exists(key)
            return result > 0
            
        except Exception as e:
            print(f"[RedisCache] exists 失败: {e}")
            return False
    
    async def clear_pattern(self, pattern: str) -> int:
        """
        批量删除匹配模式的 key
        
        Args:
            pattern: 匹配模式
        
        Returns:
            int: 删除的数量
        """
        self._init_connection()
        
        if hasattr(self, '_local_cache'):
            count = 0
            for key in list(self._local_cache.keys()):
                if pattern in key:
                    del self._local_cache[key]
                    count += 1
            return count
        
        try:
            keys = []
            async for key in self._client.scan_iter(match=pattern):
                keys.append(key)
            
            if keys:
                await self._client.delete(*keys)
            
            return len(keys)
            
        except Exception as e:
            print(f"[RedisCache] clear_pattern 失败: {e}")
            return 0
    
    async def close(self):
        """关闭 Redis 连接"""
        if hasattr(self, '_client') and self._client:
            await self._client.close()
            print("[RedisCache] Redis 连接已关闭")


redis_cache = RedisCache()
