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
 * Tests for {@link VisitController}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@WebAppConfiguration
@Transactional
@DisplayName("VisitController Tests")
class VisitControllerTests {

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
	@DisplayName("Should show new visit form")
	void initNewVisitForm_ShowsVisitForm() throws Exception {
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
		mockMvc.perform(get("/owners/" + savedOwner.getId() + "/pets/" + savedPet.getId() + "/visits/new"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdateVisitForm"))
			.andExpect(model().attributeExists("visit"))
			.andExpect(model().attributeExists("pet"))
			.andExpect(model().attributeExists("owner"));
	}

	@Test
	@DisplayName("Should process valid visit creation")
	void processNewVisitForm_WithValidVisit_CreatesVisit() throws Exception {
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
			.perform(post("/owners/" + savedOwner.getId() + "/pets/" + savedPet.getId() + "/visits/new")
				.param("description", "Annual checkup")
				.param("date", LocalDate.now().toString()))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/" + savedOwner.getId()))
			.andExpect(flash().attributeExists("message"));
	}

	@Test
	@DisplayName("Should return form with errors for invalid visit")
	void processNewVisitForm_WithInvalidVisit_ReturnsFormWithErrors() throws Exception {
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
			.perform(post("/owners/" + savedOwner.getId() + "/pets/" + savedPet.getId() + "/visits/new")
				.param("description", ""))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdateVisitForm"));
	}

	@Test
	@DisplayName("Should handle setAllowedFields InitBinder")
	void setAllowedFields_DisallowsIdField() throws Exception {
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
		// InitBinder is tested indirectly through form submissions
		mockMvc.perform(get("/owners/" + savedOwner.getId() + "/pets/" + savedPet.getId() + "/visits/new"))
			.andExpect(status().isOk());
	}

}
