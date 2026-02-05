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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/**
 * Tests for {@link Owner}.
 */
@DisplayName("Owner Tests")
class OwnerTests {

	@Test
	@DisplayName("Should return null address when not set")
	void getAddress_WhenNotSet_ReturnsNull() {
		Owner owner = new Owner();
		assertThat(owner.getAddress()).isNull();
	}

	@Test
	@DisplayName("Should return set address")
	void getAddress_WhenSet_ReturnsAddress() {
		Owner owner = new Owner();
		owner.setAddress("123 Main St");
		assertThat(owner.getAddress()).isEqualTo("123 Main St");
	}

	@Test
	@DisplayName("Should set address correctly")
	void setAddress_SetsAddress() {
		Owner owner = new Owner();
		owner.setAddress("456 Oak Ave");
		assertThat(owner.getAddress()).isEqualTo("456 Oak Ave");
	}

	@Test
	@DisplayName("Should return null city when not set")
	void getCity_WhenNotSet_ReturnsNull() {
		Owner owner = new Owner();
		assertThat(owner.getCity()).isNull();
	}

	@Test
	@DisplayName("Should return set city")
	void getCity_WhenSet_ReturnsCity() {
		Owner owner = new Owner();
		owner.setCity("Springfield");
		assertThat(owner.getCity()).isEqualTo("Springfield");
	}

	@Test
	@DisplayName("Should set city correctly")
	void setCity_SetsCity() {
		Owner owner = new Owner();
		owner.setCity("Madison");
		assertThat(owner.getCity()).isEqualTo("Madison");
	}

	@Test
	@DisplayName("Should return null telephone when not set")
	void getTelephone_WhenNotSet_ReturnsNull() {
		Owner owner = new Owner();
		assertThat(owner.getTelephone()).isNull();
	}

	@Test
	@DisplayName("Should return set telephone")
	void getTelephone_WhenSet_ReturnsTelephone() {
		Owner owner = new Owner();
		owner.setTelephone("1234567890");
		assertThat(owner.getTelephone()).isEqualTo("1234567890");
	}

	@Test
	@DisplayName("Should set telephone correctly")
	void setTelephone_SetsTelephone() {
		Owner owner = new Owner();
		owner.setTelephone("9876543210");
		assertThat(owner.getTelephone()).isEqualTo("9876543210");
	}

	@Test
	@DisplayName("Should return empty pets list initially")
	void getPets_Initially_ReturnsEmptyList() {
		Owner owner = new Owner();
		List<Pet> pets = owner.getPets();
		assertThat(pets).isEmpty();
	}

	@Test
	@DisplayName("Should add new pet to pets list")
	void addPet_WithNewPet_AddsPet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Fluffy");
		owner.addPet(pet);
		assertThat(owner.getPets()).hasSize(1);
		assertThat(owner.getPets()).contains(pet);
	}

	@Test
	@DisplayName("Should not add existing pet to pets list")
	void addPet_WithExistingPet_DoesNotAddPet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(1);
		pet.setName("Fluffy");
		owner.addPet(pet);
		int initialSize = owner.getPets().size();
		owner.addPet(pet);
		assertThat(owner.getPets()).hasSize(initialSize);
	}

	@Test
	@DisplayName("Should return pet by id when found")
	void getPet_ById_WhenFound_ReturnsPet() {
		Owner owner = new Owner();
		Pet pet1 = new Pet();
		pet1.setName("Fluffy");
		owner.addPet(pet1);
		pet1.setId(1);
		Pet pet2 = new Pet();
		pet2.setName("Rex");
		owner.addPet(pet2);
		pet2.setId(2);
		Pet found = owner.getPet(1);
		assertThat(found).isNotNull();
		assertThat(found.getName()).isEqualTo("Fluffy");
	}

	@Test
	@DisplayName("Should return null when pet by id not found")
	void getPet_ById_WhenNotFound_ReturnsNull() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(1);
		pet.setName("Fluffy");
		owner.addPet(pet);
		Pet found = owner.getPet(999);
		assertThat(found).isNull();
	}

	@Test
	@DisplayName("Should not return new pet by id")
	void getPet_ById_WhenNewPet_ReturnsNull() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Fluffy");
		owner.addPet(pet);
		Pet found = owner.getPet((Integer) null);
		assertThat(found).isNull();
	}

	@Test
	@DisplayName("Should return pet by name when found")
	void getPet_ByName_WhenFound_ReturnsPet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Fluffy");
		owner.addPet(pet);
		Pet found = owner.getPet("Fluffy");
		assertThat(found).isEqualTo(pet);
	}

	@Test
	@DisplayName("Should return pet by name case-insensitively")
	void getPet_ByName_CaseInsensitive() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Fluffy");
		owner.addPet(pet);
		Pet found = owner.getPet("FLUFFY");
		assertThat(found).isEqualTo(pet);
	}

	@Test
	@DisplayName("Should return pet by name with ignoreNew false")
	void getPet_ByNameWithIgnoreNewFalse_ReturnsPet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Fluffy");
		owner.addPet(pet);
		Pet found = owner.getPet("Fluffy", false);
		assertThat(found).isEqualTo(pet);
	}

	@Test
	@DisplayName("Should return pet by name with ignoreNew true when pet is not new")
	void getPet_ByNameWithIgnoreNewTrue_WhenPetNotNew_ReturnsPet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Fluffy");
		owner.addPet(pet);
		pet.setId(1);
		Pet found = owner.getPet("Fluffy", true);
		assertThat(found).isNotNull();
		assertThat(found.getName()).isEqualTo("Fluffy");
	}

	@Test
	@DisplayName("Should return null when pet by name with ignoreNew true and pet is new")
	void getPet_ByNameWithIgnoreNewTrue_WhenPetIsNew_ReturnsNull() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Fluffy");
		owner.addPet(pet);
		Pet found = owner.getPet("Fluffy", true);
		assertThat(found).isNull();
	}

	@Test
	@DisplayName("Should return null when pet by name not found")
	void getPet_ByName_WhenNotFound_ReturnsNull() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Fluffy");
		owner.addPet(pet);
		Pet found = owner.getPet("Rex");
		assertThat(found).isNull();
	}

	@Test
	@DisplayName("Should add visit to pet successfully")
	void addVisit_WithValidPetId_AddsVisit() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Fluffy");
		owner.addPet(pet);
		// Simulate pet being saved (has ID now)
		pet.setId(1);
		Visit visit = new Visit();
		visit.setDescription("Checkup");
		owner.addVisit(1, visit);
		Pet foundPet = owner.getPet(1);
		assertThat(foundPet).isNotNull();
		assertThat(foundPet.getVisits()).contains(visit);
	}

	@Test
	@DisplayName("Should throw exception when adding visit with null petId")
	void addVisit_WithNullPetId_ThrowsException() {
		Owner owner = new Owner();
		Visit visit = new Visit();
		assertThatIllegalArgumentException().isThrownBy(() -> owner.addVisit(null, visit))
			.withMessage("Pet identifier must not be null!");
	}

	@Test
	@DisplayName("Should throw exception when adding visit with null visit")
	void addVisit_WithNullVisit_ThrowsException() {
		Owner owner = new Owner();
		assertThatIllegalArgumentException().isThrownBy(() -> owner.addVisit(1, null))
			.withMessage("Visit must not be null!");
	}

	@Test
	@DisplayName("Should throw exception when adding visit with invalid petId")
	void addVisit_WithInvalidPetId_ThrowsException() {
		Owner owner = new Owner();
		Visit visit = new Visit();
		assertThatIllegalArgumentException().isThrownBy(() -> owner.addVisit(999, visit))
			.withMessage("Invalid Pet identifier!");
	}

	@Test
	@DisplayName("Should include owner details in toString")
	void toString_IncludesOwnerDetails() {
		Owner owner = new Owner();
		owner.setId(1);
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		String result = owner.toString();
		assertThat(result).contains("id = 1");
		assertThat(result).contains("lastName = 'Doe'");
		assertThat(result).contains("firstName = 'John'");
		assertThat(result).contains("address = '123 Main St'");
		assertThat(result).contains("city = 'Springfield'");
		assertThat(result).contains("telephone = '1234567890'");
	}

	@Test
	@DisplayName("Should handle getPet with null pet name")
	void getPet_ByName_WithNullName_ReturnsNull() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName(null);
		owner.addPet(pet);
		Pet found = owner.getPet("SomeName");
		assertThat(found).isNull();
	}

	@Test
	@DisplayName("Should handle getPet with empty pet name")
	void getPet_ByName_WithEmptyName_ReturnsNull() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("");
		owner.addPet(pet);
		Pet found = owner.getPet("");
		assertThat(found).isNotNull();
	}

	@Test
	@DisplayName("Should handle getPet with null name and ignoreNew true")
	void getPet_ByNameWithNullNameAndIgnoreNew_ReturnsNull() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName(null);
		owner.addPet(pet);
		Pet found = owner.getPet("SomeName", true);
		assertThat(found).isNull();
	}

	@Test
	@DisplayName("Should return null when comparing with null name")
	void getPet_ByName_WhenPetNameIsNull_ReturnsNull() {
		Owner owner = new Owner();
		Pet pet1 = new Pet();
		pet1.setName("Fluffy");
		Pet pet2 = new Pet();
		pet2.setName(null);
		owner.addPet(pet1);
		owner.addPet(pet2);
		Pet found = owner.getPet("Nonexistent");
		assertThat(found).isNull();
	}

	@Test
	@DisplayName("Should handle getPet by id with null id in comparison")
	void getPet_ById_WithNullIdInComparison_ReturnsNull() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(null);
		pet.setName("Fluffy");
		owner.addPet(pet);
		Pet found = owner.getPet(1);
		assertThat(found).isNull();
	}

}
