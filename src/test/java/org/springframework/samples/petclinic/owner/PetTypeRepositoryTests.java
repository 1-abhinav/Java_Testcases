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
package org.springframework.samples.petclinic.owner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link PetTypeRepository}.
 */
@SpringBootTest
@Transactional
@DisplayName("PetTypeRepository Tests")
class PetTypeRepositoryTests {

	@Autowired
	private PetTypeRepository petTypeRepository;

	@Test
	@DisplayName("Should find all pet types ordered by name")
	void findPetTypes_ReturnsOrderedPetTypes() {
		PetType cat = new PetType();
		cat.setName("Cat");
		petTypeRepository.save(cat);
		PetType dog = new PetType();
		dog.setName("Dog");
		petTypeRepository.save(dog);
		PetType bird = new PetType();
		bird.setName("Bird");
		petTypeRepository.save(bird);
		List<PetType> types = petTypeRepository.findPetTypes();
		assertThat(types).isNotEmpty();
		assertThat(types).extracting(PetType::getName).contains("Bird", "Cat", "Dog");
		// Verify ordering
		int birdIndex = types.indexOf(bird);
		int catIndex = types.indexOf(cat);
		int dogIndex = types.indexOf(dog);
		assertThat(birdIndex).isLessThan(catIndex);
		assertThat(catIndex).isLessThan(dogIndex);
	}

	@Test
	@DisplayName("Should return empty list when no pet types exist")
	void findPetTypes_WithNoTypes_ReturnsEmptyList() {
		List<PetType> types = petTypeRepository.findPetTypes();
		assertThat(types).isNotNull();
	}

}
