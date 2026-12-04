package it.polito.oop.test;

import static it.polito.oop.utils.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import diet.*;
import java.util.Collection;

class TestR1_Materials {
	private Food food = new Food();

	@BeforeEach
	void setUp() {
		food = new Food();
	}

	@Test
	void testMaterialDefinition() {
		int initialSize = food.rawMaterials().size();
		food.defineRawMaterial("Pasta", 350, 12, 72.2, 1.5);
		int finalSize = food.rawMaterials().size();

		assertEquals(0, initialSize, "Initially there should be no raw material");
		assertEquals(1, finalSize, "Expecting one product");
	}

	@Test
	void testRawMaterialsCollection() {
		food.defineRawMaterial("Pasta", 350, 12, 72.2, 1.5);

		Collection<NutritionalElement> c = food.rawMaterials();

		NutritionalElement en = c.iterator().next();

		assertEquals("Pasta", en.getName(), "Wrong material name");
		assertEquals(350, en.getCalories(), 0.001, "Wrong material calories");
		assertEquals(12, en.getProteins(), 0.001, "Wrong material proteins");
		assertEquals(72.2, en.getCarbs(), 0.001, "Wrong material carbs");
		assertEquals(1.5, en.getFat(), 0.001, "Wrong material fat");
		assertTrue(en.per100g(), "Material should report value per 100 grams");
	}

	@Test
	void testRawMaterials() {
		food.defineRawMaterial("Pasta", 350, 12, 72.2, 1.5);
		NutritionalElement en = food.getRawMaterial("Pasta");

		assertEquals("Pasta", en.getName(), "Wrong material name");
		assertEquals(350, en.getCalories(), 0.001, "Wrong material calories");
		assertEquals(12, en.getProteins(), 0.001, "Wrong material proteins");
		assertEquals(72.2, en.getCarbs(), 0.001, "Wrong material carbs");
		assertEquals(1.5, en.getFat(), 0.001, "Wrong material fat");
		assertTrue(en.per100g(), "Material should report value per 100 grams");
	}

	@Test
	void testRawMaterialsCollectionsSorted() {
		food.defineRawMaterial("Zucchero", 400, 0, 100, 0);
		food.defineRawMaterial("Mais", 70, 2.7, 12, 1.3);
		food.defineRawMaterial("Pasta", 350, 12, 72.2, 1.5);

		assertSorted(food.rawMaterials(),NutritionalElement::getName,
					 "Raw materials are not sorted");
	}

    @Test
    void testProductDefinition(){
        int initialSize = food.products().size();
        food.defineProduct("Cracker", 111, 2.6, 17.2, 3.5);
        int finalSize = food.products().size();

        assertEquals(0, initialSize, "Initially there should be no product");
        assertEquals(1, finalSize, "Expecting one product");
    }

    @Test
    void testProductCollection(){
        food.defineProduct("Cracker", 111, 2.6, 17.2, 3.5);

        Collection<NutritionalElement> c = food.products();

        assertNotNull(c, "Missing products");
        NutritionalElement en = c.iterator().next();

        assertEquals("Cracker", en.getName(), "Wrong product name");
        assertEquals(111, en.getCalories(), 0.001, "Wrong product calories value");
        assertEquals(2.6, en.getProteins(), 0.001, "Wrong product proteins value");
        assertEquals(17.2, en.getCarbs(), 0.001, "Wrong product carbs value");
        assertEquals(3.5, en.getFat(), 0.001, "Wrong product fat value");
        assertFalse(en.per100g(), "Values should be per whole product");
    }

    @Test
    void testProduct(){
        food.defineProduct("Cracker", 111, 2.6, 17.2, 3.5);
        NutritionalElement en = food.getProduct("Cracker");

        assertNotNull(en, "Missing product");

        assertEquals("Cracker", en.getName(), "Wrong product name");
        assertEquals(111, en.getCalories(), 0.001, "Wrong product calories value");
        assertEquals(2.6, en.getProteins(), 0.001, "Wrong product proteins value");
        assertEquals(17.2, en.getCarbs(), 0.001, "Wrong product carbs value");
        assertEquals(3.5, en.getFat(), 0.001, "Wrong product fat value");
        assertFalse(en.per100g(), "Values should be per whole product");
    }

    @Test
    void testProductCollectionSorted(){
        food.defineProduct("Cornetto Cioccolato", 230, 3, 27, 11);
        food.defineProduct("Barretta Bueno", 122, 2, 10.6, 8);
        food.defineProduct("Mozzarella Light", 206, 25, 2, 11.25);
        food.defineProduct("Cracker", 111, 2.6, 17.2, 3.5);

        assertSorted(food.products(),NutritionalElement::getName,
                     "Products are not sorted");
    }


}
