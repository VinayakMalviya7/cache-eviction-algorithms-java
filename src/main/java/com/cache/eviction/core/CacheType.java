package com.cache.eviction.core;

/**
 * Enumeration of available cache eviction strategies.
 */
public enum CacheType {
    /** Least Recently Used */
    LRU,
    
    /** Least Frequently Used */
    LFU,
    
    /** First In First Out */
    FIFO,
    
    /** Most Recently Used */
    MRU,
    
    /** Random Replacement */
    RANDOM,
    
    /** Adaptive Replacement Cache */
    ARC
}
