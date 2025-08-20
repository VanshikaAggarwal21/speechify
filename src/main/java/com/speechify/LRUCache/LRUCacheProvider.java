package com.speechify.LRUCache;

/**
 *
 * Use the provided com.speechify.LRUCacheProviderTest in `src/test/java/LruCacheTest.java` to validate your
 * implementation.
 *
 * You may:
 *  - Read online API references for Java standard library or JVM collections.
 * You must not:
 *  - Read guides about how to code an LRU cache.
 */
import java.util.*;

public class LRUCacheProvider {
    public static <T> LRUCache<T> createLRUCache(CacheLimits options) {
        final int max = options.getMaxItemsCount();
        return new LruImpl<>(max);
    }

    static final class LruImpl<T> implements LRUCache<T> {
        private final int max;
        private final Map<String, T> map;

        LruImpl(int max){
            if(max<=0) throw new IllegalArgumentException("max must be greater than 0");
            this.max=max;

            this.map = new LinkedHashMap<>(16,0.75f,true){

                @Override
                protected boolean removeEldestEntry(Map.Entry<String , T> e){
                    return size()> LruImpl.this.max;
                }
            };
        }
        @Override public synchronized T get(String key){
            return map.get(key);
        }

        @Override public synchronized void set(String key, T value){
            map.put(key,value);
        }
    }
}



