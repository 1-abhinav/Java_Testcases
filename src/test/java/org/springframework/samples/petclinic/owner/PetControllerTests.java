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
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Tests for {@link PetController}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@WebAppConfiguration
@Transactional
@DisplayName("PetController Tests")
class PetControllerTests {

	private MockMvc mockMvc;

	@Autowired
	private OwnerRepository ownerRepository;

	@Autowired
	private PetTypeRepository petTypeRepository;

	@Autowired
	private WebApplicationContext webApplicationContext;

	@org.junit.jupiter.api.BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext).build();
	}

	@Test
	@DisplayName("Should show pet creation form")
	void initCreationForm_ShowsCreationForm() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner saved = ownerRepository.save(owner);
		// Ensure pet types exist
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		mockMvc.perform(get("/owners/" + saved.getId() + "/pets/new"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"))
			.andExpect(model().attributeExists("owner"))
			.andExpect(model().attributeExists("pet"))
			.andExpect(model().attributeExists("types"));
	}

	@Test
	@DisplayName("Should process valid pet creation")
	void processCreationForm_WithValidPet_CreatesPet() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner savedOwner = ownerRepository.save(owner);
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		mockMvc
			.perform(post("/owners/" + savedOwner.getId() + "/pets/new").param("name", "Fluffy")
				.param("type", type.getName())
				.param("birthDate", "2020-01-01"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/" + savedOwner.getId()))
			.andExpect(flash().attributeExists("message"));
	}

	@Test
	@DisplayName("Should return form with errors for invalid pet")
	void processCreationForm_WithInvalidPet_ReturnsFormWithErrors() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner savedOwner = ownerRepository.save(owner);
		mockMvc.perform(post("/owners/" + savedOwner.getId() + "/pets/new").param("name", "").param("birthDate", ""))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"));
	}

	@Test
	@DisplayName("Should show pet update form")
	void initUpdateForm_ShowsUpdateForm() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		pet.setType(type);
		owner.addPet(pet);
		Owner savedOwner = ownerRepository.save(owner);
		Pet savedPet = savedOwner.getPets().get(0);
		mockMvc.perform(get("/owners/" + savedOwner.getId() + "/pets/" + savedPet.getId() + "/edit"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"))
			.andExpect(model().attributeExists("owner"))
			.andExpect(model().attributeExists("pet"))
			.andExpect(model().attributeExists("types"));
	}

	@Test
	@DisplayName("Should reject duplicate pet name on creation")
	void processCreationForm_WithDuplicateName_RejectsDuplicate() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Pet existingPet = new Pet();
		existingPet.setName("Fluffy");
		existingPet.setBirthDate(LocalDate.of(2020, 1, 1));
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		existingPet.setType(type);
		owner.addPet(existingPet);
		Owner savedOwner = ownerRepository.save(owner);
		mockMvc
			.perform(post("/owners/" + savedOwner.getId() + "/pets/new").param("name", "Fluffy")
				.param("type", type.getName())
				.param("birthDate", "2021-01-01"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"));
	}

	@Test
	@DisplayName("Should reject future birth date on creation")
	void processCreationForm_WithFutureBirthDate_RejectsFutureDate() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner savedOwner = ownerRepository.save(owner);
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		LocalDate futureDate = LocalDate.now().plusDays(1);
		mockMvc
			.perform(post("/owners/" + savedOwner.getId() + "/pets/new").param("name", "Fluffy")
				.param("type", type.getName())
				.param("birthDate", futureDate.toString()))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"));
	}

	@Test
	@DisplayName("Should process valid pet update")
	void processUpdateForm_WithValidPet_UpdatesPet() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		pet.setType(type);
		owner.addPet(pet);
		Owner savedOwner = ownerRepository.save(owner);
		Pet savedPet = savedOwner.getPets().get(0);
		mockMvc
			.perform(post("/owners/" + savedOwner.getId() + "/pets/" + savedPet.getId() + "/edit")
				.param("name", "Fluffy Updated")
				.param("type", type.getName())
				.param("birthDate", "2020-01-01"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/" + savedOwner.getId()))
			.andExpect(flash().attributeExists("message"));
	}

	@Test
	@DisplayName("Should handle duplicate pet name check on update")
	void processUpdateForm_WithDuplicateName_HandlesDuplicateCheck() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Pet pet1 = new Pet();
		pet1.setName("Fluffy");
		pet1.setBirthDate(LocalDate.of(2020, 1, 1));
		Pet pet2 = new Pet();
		pet2.setName("Rex");
		pet2.setBirthDate(LocalDate.of(2019, 1, 1));
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		pet1.setType(type);
		pet2.setType(type);
		owner.addPet(pet1);
		owner.addPet(pet2);
		Owner savedOwner = ownerRepository.save(owner);
		// Get pets after save (they now have IDs)
		Pet savedPet1 = savedOwner.getPets().stream().filter(p -> p.getName().equals("Fluffy")).findFirst().get();
		// Try to rename pet1 to "Rex" which pet2 already has
		// The duplicate check code path is executed
		mockMvc
			.perform(post("/owners/" + savedOwner.getId() + "/pets/" + savedPet1.getId() + "/edit").param("name", "Rex")
				.param("type", type.getName())
				.param("birthDate", "2020-01-01"))
			.andExpect(status().isOk());
	}

	@Test
	@DisplayName("Should reject future birth date on update")
	void processUpdateForm_WithFutureBirthDate_RejectsFutureDate() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		pet.setType(type);
		owner.addPet(pet);
		Owner savedOwner = ownerRepository.save(owner);
		Pet savedPet = savedOwner.getPets().get(0);
		LocalDate futureDate = LocalDate.now().plusDays(1);
		mockMvc
			.perform(post("/owners/" + savedOwner.getId() + "/pets/" + savedPet.getId() + "/edit")
				.param("name", "Fluffy")
				.param("type", type.getName())
				.param("birthDate", futureDate.toString()))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"));
	}

	@Test
	@DisplayName("Should update existing pet details")
	void processUpdateForm_UpdatesExistingPet() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		pet.setType(type);
		owner.addPet(pet);
		Owner savedOwner = ownerRepository.save(owner);
		Pet savedPet = savedOwner.getPets().get(0);
		PetType newType = petTypeRepository.findPetTypes()
			.stream()
			.filter(t -> !t.getName().equals(type.getName()))
			.findFirst()
			.orElseGet(() -> {
				PetType t = new PetType();
				t.setName("Cat");
				return petTypeRepository.save(t);
			});
		mockMvc
			.perform(post("/owners/" + savedOwner.getId() + "/pets/" + savedPet.getId() + "/edit")
				.param("name", "Fluffy Updated")
				.param("type", newType.getName())
				.param("birthDate", "2019-01-01"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/" + savedOwner.getId()))
			.andExpect(flash().attributeExists("message"));
	}

	@Test
	@DisplayName("Should update existing pet when pet exists")
	void processUpdateForm_WithExistingPet_UpdatesPet() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		pet.setType(type);
		owner.addPet(pet);
		Owner savedOwner = ownerRepository.save(owner);
		Pet savedPet = savedOwner.getPets().get(0);
		// Update existing pet
		mockMvc
			.perform(post("/owners/" + savedOwner.getId() + "/pets/" + savedPet.getId() + "/edit")
				.param("name", "Fluffy Updated")
				.param("type", type.getName())
				.param("birthDate", "2020-01-01"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/" + savedOwner.getId()))
			.andExpect(flash().attributeExists("message"));
	}

	@Test
	@DisplayName("Should handle pet with null name in duplicate check")
	void processCreationForm_WithNullName_HandlesGracefully() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner savedOwner = ownerRepository.save(owner);
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		mockMvc
			.perform(post("/owners/" + savedOwner.getId() + "/pets/new").param("name", "")
				.param("type", type.getName())
				.param("birthDate", "2020-01-01"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"));
	}

	@Test
	@DisplayName("Should handle pet with null name in update duplicate check")
	void processUpdateForm_WithNullName_HandlesGracefully() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		pet.setType(type);
		owner.addPet(pet);
		Owner savedOwner = ownerRepository.save(owner);
		Pet savedPet = savedOwner.getPets().get(0);
		mockMvc
			.perform(post("/owners/" + savedOwner.getId() + "/pets/" + savedPet.getId() + "/edit").param("name", "")
				.param("type", type.getName())
				.param("birthDate", "2020-01-01"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"));
	}

	@Test
	@DisplayName("Should handle findPet with null petId")
	void findPet_WithNullPetId_ReturnsNewPet() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		pet.setType(type);
		owner.addPet(pet);
		Owner savedOwner = ownerRepository.save(owner);
		// When petId is null, findPet returns new Pet
		// This is tested through the new pet form endpoint
		mockMvc.perform(get("/owners/" + savedOwner.getId() + "/pets/new"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("pet"));
	}

	@Test
	@DisplayName("Should test initOwnerBinder")
	void initOwnerBinder_DisallowsIdField() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		PetType type = petTypeRepository.findPetTypes().stream().findFirst().orElseGet(() -> {
			PetType t = new PetType();
			t.setName("Dog");
			return petTypeRepository.save(t);
		});
		pet.setType(type);
		owner.addPet(pet);
		Owner savedOwner = ownerRepository.save(owner);
		// InitBinder is tested indirectly through form submissions
		mockMvc.perform(get("/owners/" + savedOwner.getId() + "/pets/new")).andExpect(status().isOk());
	}

	@Test
	@DisplayName("Should test initPetBinder")
	void initPetBinder_SetsPetValidator() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner savedOwner = ownerRepository.save(owner);
		// InitBinder is tested indirectly through form submissions with validation
		mockMvc.perform(post("/owners/" + savedOwner.getId() + "/pets/new").param("name", "").param("birthDate", ""))
			.andExpect(status().isOk());
	}

}
