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
package org.springframework.samples.petclinic.vet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link Vets}.
 */
@DisplayName("Vets Tests")
class VetsTests {

	@Test
	@DisplayName("Should return empty list when vets is null")
	void getVetList_WhenVetsIsNull_ReturnsEmptyList() {
		Vets vets = new Vets();
		List<Vet> vetList = vets.getVetList();
		assertThat(vetList).isNotNull();
		assertThat(vetList).isEmpty();
	}

	@Test
	@DisplayName("Should initialize and return list")
	void getVetList_InitializesAndReturnsList() {
		Vets vets = new Vets();
		List<Vet> vetList1 = vets.getVetList();
		List<Vet> vetList2 = vets.getVetList();
		assertThat(vetList1).isSameAs(vetList2);
	}

	@Test
	@DisplayName("Should add vets to list")
	void getVetList_AllowsAddingVets() {
		Vets vets = new Vets();
		Vet vet1 = new Vet();
		vet1.setFirstName("John");
		vet1.setLastName("Doe");
		Vet vet2 = new Vet();
		vet2.setFirstName("Jane");
		vet2.setLastName("Smith");
		vets.getVetList().add(vet1);
		vets.getVetList().add(vet2);
		assertThat(vets.getVetList()).hasSize(2);
		assertThat(vets.getVetList()).contains(vet1, vet2);
	}

}
