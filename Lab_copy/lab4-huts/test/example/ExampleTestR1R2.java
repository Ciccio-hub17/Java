package example;

import org.junit.jupiter.api.Test;

import it.polito.oop.utils.Requirement;

import static org.junit.jupiter.api.Assertions.*;

import mountainhuts.*;

import java.io.IOException;
import java.util.Collection;

class ExampleTestR1R2 {

	@Test @Requirement(1)
	void testR1() throws HutException {
		Region r = new Region("Piemonte");
		
		Municipality acceglio = r.createMunicipality("Acceglio", "Cuneo", 1200);
		assertNotNull(acceglio, "Missing municipality");
		assertEquals("Acceglio", acceglio.getName(), "Wrong municipality name");
		assertEquals("Cuneo", acceglio.getProvince(), "Wrong province province");

		assertThrows(HutException.class, 
					 ()->r.createMunicipality("Acceglio", "Cuneo", 1200),
					 "Duplicate municipality should generate exception"
		);
		
		r.createMunicipality("Bobbio Pellice", "Torino", 732);
		
		Collection<Municipality> ms = r.getMunicipalities();
		
		assertNotNull(ms, "Missing municipalities");
		assertEquals(2, ms.size(), "Wrong number of municipalities");
		
		MountainHut h = r.createMountainHut("Campo Base", 1660, "Rifugio Escursionistico",
										   32, acceglio);
		
		assertNotNull(h, "Missing hut");
		assertEquals("Campo Base", h.getName(), "Wrong hut name");
		assertSame(acceglio, h.getMunicipality(), "Wrong hut municipality");

		Collection<MountainHut> hs = r.getMountainHuts();
		
		assertNotNull(hs, "Missing huts");
		assertEquals(1, hs.size(), "Wrong number of huts");
	}


	@Test @Requirement(2)
	void testR2() throws IOException {
		Region r = Region.fromFile("Piemonte", "data/mountain_huts.csv");

		assertNotNull(r, "No region from file");

		Collection<Municipality> municipalities = r.getMunicipalities();
		assertNotNull(municipalities, "Missing municipalities");
		assertEquals(94, municipalities.size(), "Wrong number of municipalities");

		Collection<MountainHut> mountainHuts = r.getMountainHuts();
		assertNotNull(mountainHuts, "Missing mountain huts");
		assertEquals(167, mountainHuts.size(), "Wrong number of mountain huts");
	}

}
