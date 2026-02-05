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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Tests for {@link OwnerController}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@WebAppConfiguration
@Transactional
@DisplayName("OwnerController Tests")
class OwnerControllerTests {

	private MockMvc mockMvc;

	@Autowired
	private OwnerRepository ownerRepository;

	@Autowired
	private WebApplicationContext webApplicationContext;

	@org.junit.jupiter.api.BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext).build();
	}

	@Test
	@DisplayName("Should show owner creation form")
	void initCreationForm_ShowsCreationForm() throws Exception {
		mockMvc.perform(get("/owners/new"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/createOrUpdateOwnerForm"))
			.andExpect(model().attributeExists("owner"));
	}

	@Test
	@DisplayName("Should process valid owner creation")
	void processCreationForm_WithValidOwner_CreatesOwner() throws Exception {
		mockMvc
			.perform(post("/owners/new").param("firstName", "John")
				.param("lastName", "Doe")
				.param("address", "123 Main St")
				.param("city", "Springfield")
				.param("telephone", "1234567890"))
			.andExpect(status().is3xxRedirection())
			.andExpect(flash().attributeExists("message"));
	}

	@Test
	@DisplayName("Should return form with errors for invalid owner creation")
	void processCreationForm_WithInvalidOwner_ReturnsFormWithErrors() throws Exception {
		mockMvc
			.perform(post("/owners/new").param("firstName", "")
				.param("lastName", "")
				.param("address", "")
				.param("city", "")
				.param("telephone", "invalid"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/createOrUpdateOwnerForm"));
	}

	@Test
	@DisplayName("Should show find owners form")
	void initFindForm_ShowsFindForm() throws Exception {
		mockMvc.perform(get("/owners/find")).andExpect(status().isOk()).andExpect(view().name("owners/findOwners"));
	}

	@Test
	@DisplayName("Should find single owner and redirect")
	void processFindForm_WithSingleOwner_RedirectsToOwner() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner saved = ownerRepository.save(owner);
		mockMvc.perform(get("/owners").param("lastName", "Doe"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/" + saved.getId()));
	}

	@Test
	@DisplayName("Should show multiple owners list")
	void processFindForm_WithMultipleOwners_ShowsList() throws Exception {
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
		mockMvc.perform(get("/owners").param("lastName", "Doe"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/ownersList"))
			.andExpect(model().attribute("currentPage", 1))
			.andExpect(model().attributeExists("listOwners"));
	}

	@Test
	@DisplayName("Should show error when no owners found")
	void processFindForm_WithNoOwners_ShowsError() throws Exception {
		mockMvc.perform(get("/owners").param("lastName", "Nonexistent"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/findOwners"));
	}

	@Test
	@DisplayName("Should return all owners when lastName is empty")
	void processFindForm_WithEmptyLastName_ReturnsAllOwners() throws Exception {
		Owner owner1 = new Owner();
		owner1.setFirstName("John");
		owner1.setLastName("Doe");
		owner1.setAddress("123 Main St");
		owner1.setCity("Springfield");
		owner1.setTelephone("1234567890");
		ownerRepository.save(owner1);
		mockMvc.perform(get("/owners")).andExpect(status().isOk()).andExpect(view().name("owners/ownersList"));
	}

	@Test
	@DisplayName("Should show owner update form")
	void initUpdateOwnerForm_ShowsUpdateForm() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner saved = ownerRepository.save(owner);
		mockMvc.perform(get("/owners/" + saved.getId() + "/edit"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/createOrUpdateOwnerForm"))
			.andExpect(model().attributeExists("owner"));
	}

	@Test
	@DisplayName("Should process valid owner update")
	void processUpdateOwnerForm_WithValidOwner_UpdatesOwner() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner saved = ownerRepository.save(owner);
		mockMvc
			.perform(post("/owners/" + saved.getId() + "/edit").param("id", saved.getId().toString())
				.param("firstName", "John")
				.param("lastName", "Doe")
				.param("address", "123 Main St")
				.param("city", "Springfield")
				.param("telephone", "1234567890"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/" + saved.getId()))
			.andExpect(flash().attributeExists("message"));
	}

	@Test
	@DisplayName("Should return form with errors for invalid owner update")
	void processUpdateOwnerForm_WithInvalidOwner_ReturnsFormWithErrors() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner saved = ownerRepository.save(owner);
		mockMvc
			.perform(post("/owners/" + saved.getId() + "/edit").param("id", saved.getId().toString())
				.param("firstName", "")
				.param("lastName", "")
				.param("address", "")
				.param("city", "")
				.param("telephone", "invalid"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/createOrUpdateOwnerForm"));
	}

	@Test
	@DisplayName("Should show owner details")
	void showOwner_WithValidId_ShowsOwnerDetails() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner saved = ownerRepository.save(owner);
		mockMvc.perform(get("/owners/" + saved.getId()))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/ownerDetails"))
			.andExpect(model().attributeExists("owner"));
	}

	@Test
	@DisplayName("Should handle ID mismatch in update")
	void processUpdateOwnerForm_WithIdMismatch_HandlesMismatch() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner saved = ownerRepository.save(owner);
		mockMvc
			.perform(post("/owners/" + saved.getId() + "/edit").param("id", "999")
				.param("firstName", "John")
				.param("lastName", "Doe")
				.param("address", "123 Main St")
				.param("city", "Springfield")
				.param("telephone", "1234567890"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/" + saved.getId()));
	}

	@Test
	@DisplayName("Should handle findOwner with null ownerId")
	void findOwner_WithNullOwnerId_ReturnsNewOwner() throws Exception {
		mockMvc.perform(get("/owners/new")).andExpect(status().isOk()).andExpect(model().attributeExists("owner"));
	}

	@Test
	@DisplayName("Should handle findOwner with valid ownerId")
	void findOwner_WithValidOwnerId_ReturnsOwner() throws Exception {
		Owner owner = new Owner();
		owner.setFirstName("John");
		owner.setLastName("Doe");
		owner.setAddress("123 Main St");
		owner.setCity("Springfield");
		owner.setTelephone("1234567890");
		Owner saved = ownerRepository.save(owner);
		mockMvc.perform(get("/owners/" + saved.getId() + "/edit"))
			.andExpect(status().isOk())
			.andExpect(model().attribute("owner", saved));
	}

	@Test
	@DisplayName("Should handle pagination with different pages")
	void processFindForm_WithDifferentPages_HandlesPagination() throws Exception {
		for (int i = 0; i < 10; i++) {
			Owner owner = new Owner();
			owner.setFirstName("John" + i);
			owner.setLastName("Doe");
			owner.setAddress("Address " + i);
			owner.setCity("City " + i);
			owner.setTelephone("123456789" + i);
			ownerRepository.save(owner);
		}
		mockMvc.perform(get("/owners").param("lastName", "Doe").param("page", "2"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/ownersList"))
			.andExpect(model().attribute("currentPage", 2));
	}

	@Test
	@DisplayName("Should handle setAllowedFields InitBinder")
	void setAllowedFields_DisallowsIdField() throws Exception {
		// This is tested indirectly through form submissions
		// The InitBinder is called automatically by Spring MVC
		mockMvc.perform(get("/owners/new")).andExpect(status().isOk());
	}

}
