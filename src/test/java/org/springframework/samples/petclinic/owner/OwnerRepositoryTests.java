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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link OwnerRepository}.
 */
@SpringBootTest
@Transactional
@DisplayName("OwnerRepository Tests")
class OwnerRepositoryTests {

	@Autowired
	private OwnerRepository ownerRepository;

	@Test
	@DisplayName("Should find owner by id")
	void findById_WithValidId_ReturnsOwner() {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner saved = ownerRepository.save(owner);
		Optional<Owner> found = ownerRepository.findById(saved.getId());
		assertThat(found).isPresent();
		assertThat(found.get().getLastName()).isEqualTo("Doe");
	}

	@Test
	@DisplayName("Should return empty when owner not found")
	void findById_WithInvalidId_ReturnsEmpty() {
		Optional<Owner> found = ownerRepository.findById(999);
		assertThat(found).isEmpty();
	}

	@Test
	@DisplayName("Should find owners by last name starting with")
	void findByLastNameStartingWith_WithPrefix_ReturnsMatchingOwners() {
		Owner owner1 = new Owner();
		owner1.setFirstName("John");
		owner1.setLastName("Doe");
		owner1.setAddress("123 Main St");
		owner1.setCity("Springfield");
		owner1.setTelephone("1234567890");
		ownerRepository.save(owner1);
		Owner owner2 = new Owner();
		owner2.setFirstName("Jane");
		owner2.setLastName("Doe");
		owner2.setAddress("456 Oak Ave");
		owner2.setCity("Madison");
		owner2.setTelephone("9876543210");
		ownerRepository.save(owner2);
		Owner owner3 = new Owner();
		owner3.setFirstName("Bob");
		owner3.setLastName("Smith");
		owner3.setAddress("789 Elm St");
		owner3.setCity("Chicago");
		owner3.setTelephone("5555555555");
		ownerRepository.save(owner3);
		Pageable pageable = PageRequest.of(0, 5);
		Page<Owner> result = ownerRepository.findByLastNameStartingWith("Doe", pageable);
		assertThat(result.getContent()).hasSize(2);
		assertThat(result.getContent()).extracting(Owner::getLastName).containsOnly("Doe");
	}

	@Test
	@DisplayName("Should find owners with pagination")
	void findByLastNameStartingWith_WithPagination_ReturnsPaginatedResults() {
		for (int i = 0; i < 10; i++) {
			Owner owner = new Owner();
			owner.setFirstName("John" + i);
			owner.setLastName("Doe");
			owner.setAddress("Address " + i);
			owner.setCity("City " + i);
			owner.setTelephone("123456789" + i);
			ownerRepository.save(owner);
		}
		Pageable pageable = PageRequest.of(0, 5);
		Page<Owner> result = ownerRepository.findByLastNameStartingWith("Doe", pageable);
		assertThat(result.getContent()).hasSize(5);
		assertThat(result.getTotalPages()).isEqualTo(2);
		assertThat(result.getTotalElements()).isEqualTo(10L);
	}

	@Test
	@DisplayName("Should return empty page when no owners found")
	void findByLastNameStartingWith_WithNoMatches_ReturnsEmptyPage() {
		Pageable pageable = PageRequest.of(0, 5);
		Page<Owner> result = ownerRepository.findByLastNameStartingWith("Nonexistent", pageable);
		assertThat(result.getContent()).isEmpty();
		assertThat(result.getTotalElements()).isZero();
	}

	@Test
	@DisplayName("Should find owners with empty prefix")
	void findByLastNameStartingWith_WithEmptyPrefix_ReturnsAllOwners() {
		Owner owner1 = new Owner();
		owner1.setFirstName("John");
		owner1.setLastName("Doe");
		owner1.setAddress("123 Main St");
		owner1.setCity("Springfield");
		owner1.setTelephone("1234567890");
		ownerRepository.save(owner1);
		Owner owner2 = new Owner();
		owner2.setFirstName("Jane");
		owner2.setLastName("Smith");
		owner2.setAddress("456 Oak Ave");
		owner2.setCity("Madison");
		owner2.setTelephone("9876543210");
		ownerRepository.save(owner2);
		Pageable pageable = PageRequest.of(0, 5);
		Page<Owner> result = ownerRepository.findByLastNameStartingWith("", pageable);
		// There may be existing data from other tests, so check at least our 2 owners
		assertThat(result.getContent().size()).isGreaterThanOrEqualTo(2);
		assertThat(result.getContent()).extracting(Owner::getLastName).contains("Doe", "Smith");
	}

}
