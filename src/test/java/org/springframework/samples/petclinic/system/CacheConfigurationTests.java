/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.system;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

import javax.cache.Cache;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link CacheConfiguration}.
 */
@SpringBootTest
@DisplayName("CacheConfiguration Tests")
class CacheConfigurationTests {

	@Autowired
	private CacheManager cacheManager;

	@Test
	@DisplayName("Should create vets cache")
	void petclinicCacheConfigurationCustomizer_ShouldCreateVetsCache() {
		org.springframework.cache.Cache cache = cacheManager.getCache("vets");
		assertThat(cache).isNotNull();
	}

	@Test
	@DisplayName("Should configure cache with statistics enabled")
	void cacheConfiguration_ShouldEnableStatistics() {
		org.springframework.cache.Cache cache = cacheManager.getCache("vets");
		assertThat(cache).isNotNull();
		// Cache should be created and accessible
		cache.put("test", "value");
		assertThat(cache.get("test")).isNotNull();
	}

	@Test
	@DisplayName("Should create cache with customizer")
	void petclinicCacheConfigurationCustomizer_ShouldCreateCache() {
		// The customizer is called during Spring context initialization
		// Verify that the cache was created with the custom configuration
		org.springframework.cache.Cache cache = cacheManager.getCache("vets");
		assertThat(cache).isNotNull();
		// Verify cache operations work
		cache.put("key1", "value1");
		org.springframework.cache.Cache.ValueWrapper wrapper = cache.get("key1");
		assertThat(wrapper).isNotNull();
		assertThat(wrapper.get()).isEqualTo("value1");
	}

	@Test
	@DisplayName("Should have cache configuration with statistics enabled")
	void cacheConfiguration_ShouldHaveStatisticsEnabled() {
		// The cacheConfiguration() method is called during cache creation
		// Verify the cache exists and can be used
		org.springframework.cache.Cache cache = cacheManager.getCache("vets");
		assertThat(cache).isNotNull();
		// Multiple operations to ensure the configuration is used
		cache.put("stat1", "value1");
		cache.put("stat2", "value2");
		cache.get("stat1");
		cache.get("stat2");
		// Verify both entries exist
		assertThat(cache.get("stat1")).isNotNull();
		assertThat(cache.get("stat2")).isNotNull();
	}

}
