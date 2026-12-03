package com.arpro.artrafficsigns;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.arpro.artrafficsigns.model.SignCategory;
import com.arpro.artrafficsigns.model.TrafficSign;
import com.arpro.artrafficsigns.model.TrafficSignsDataset;

import org.junit.Test;

public class TrafficSignsDatasetTest {

    @Test
    public void datasetContainsAll12IndianRtoSigns() {
        assertEquals(12, TrafficSignsDataset.getAllSigns().size());
        assertFalse(TrafficSignsDataset.filter(SignCategory.MANDATORY, "").isEmpty());
        assertFalse(TrafficSignsDataset.filter(SignCategory.CAUTIONARY, "").isEmpty());
        assertFalse(TrafficSignsDataset.filter(SignCategory.INFORMATORY, "").isEmpty());
    }

    @Test
    public void searchFindsExpectedSign() {
        TrafficSign stop = TrafficSignsDataset.findById("stop");
        assertNotNull(stop);
        assertEquals("Stop", stop.getName());
        assertTrue(TrafficSignsDataset.filter(null, "Hospital").size() >= 1);
    }
}
