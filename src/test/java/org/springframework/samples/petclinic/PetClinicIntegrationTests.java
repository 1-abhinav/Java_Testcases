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
package org.springframework.samples.petclinic;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.owner.PetType;
import org.springframework.samples.petclinic.owner.PetTypeRepository;
import org.springframework.samples.petclinic.owner.Visit;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.samples.petclinic.vet.VetRepository;

import java.time.LocalDate;
import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the PetClinic application.
 */
@SpringBootTest
@DisplayName("PetClinic Integration Tests")
class PetClinicIntegrationTests {

	@Autowired
	private OwnerRepository ownerRepository;

	@Autowired
	private PetTypeRepository petTypeRepository;

	@Autowired
	private VetRepository vetRepository;

	@Test
	@DisplayName("Should load application context")
	void contextLoads() {
		assertThat(ownerRepository).isNotNull();
		assertThat(petTypeRepository).isNotNull();
		assertThat(vetRepository).isNotNull();
	}

	@Test
	@DisplayName("Should create owner, add pet, add visit, and view owner")
	void createOwnerAddPetAddVisitViewOwner_CompleteWorkflow() {
		// Create owner
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner savedOwner = ownerRepository.save(owner);
		assertThat(savedOwner.getId()).isNotNull();

		// Get pet type
		PetType petType = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType type = new PetType();
			type.setName("Dog");
			return petTypeRepository.save(type);
		});

		// Add pet
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		pet.setType(petType);
		savedOwner.addPet(pet);
		ownerRepository.save(savedOwner);
		assertThat(savedOwner.getPets()).hasSize(1);
		assertThat(savedOwner.getPet("Fluffy")).isNotNull();

		// Add visit
		Pet savedPet = savedOwner.getPet("Fluffy");
		assertThat(savedPet).isNotNull();
		Visit visit = new Visit();
		visit.setDescription("Annual checkup");
		visit.setDate(LocalDate.now());
		savedPet.addVisit(visit);
		ownerRepository.save(savedOwner);
		assertThat(savedPet.getVisits()).hasSize(1);

		// View owner
		Owner foundOwner = ownerRepository.findById(savedOwner.getId()).orElse(null);
		assertThat(foundOwner).isNotNull();
		assertThat(foundOwner.getPets()).hasSize(1);
		assertThat(foundOwner.getPet("Fluffy").getVisits()).hasSize(1);
	}

	@Test
	@DisplayName("Should search owners and edit owner")
	void searchOwnersAndEditOwner_CompleteWorkflow() {
		// Create owners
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

		// Search owners
		org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 5);
		org.springframework.data.domain.Page<Owner> results = ownerRepository.findByLastNameStartingWith("Doe",
				pageable);
		assertThat(results.getContent()).hasSize(2);

		// Edit owner
		Owner foundOwner = results.getContent().get(0);
		foundOwner.setAddress("789 Updated St");
		foundOwner.setCity("Updated City");
		Owner updatedOwner = ownerRepository.save(foundOwner);
		assertThat(updatedOwner.getAddress()).isEqualTo("789 Updated St");
		assertThat(updatedOwner.getCity()).isEqualTo("Updated City");
	}

	@Test
	@DisplayName("Should view vets list")
	void viewVetsList_CompleteWorkflow() {
		// View vets list (VetRepository doesn't have save method)
		Collection<Vet> vets = vetRepository.findAll();
		assertThat(vets).isNotNull();
	}

}
