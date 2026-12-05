/*
 * ============================================================================
 * GNU General Public License
 * ============================================================================
 *
 * Copyright (C) 2025 Radix IoT LLC. All rights reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 *
 * When signing a commercial license with Radix IoT LLC,
 * the following extension to GPL is made. A special exception to the GPL is
 * included to allow you to distribute a combined work that includes BAcnet4J
 * without being obliged to provide the source code for any proprietary components.
 *
 * See www.radixiot.com for commercial license options.
 */

package com.serotonin.bacnet4j.util.sero;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ByteQueueTest {
    @Test(timeout = 10_000)
    public void pushToAZeroLengthQueue() {
        ByteQueue single = new ByteQueue(0);
        single.push((byte) 1);
        assertEquals(1, single.size());
        assertEquals(1, single.pop());

        ByteQueue array = new ByteQueue(new byte[0]);
        array.push(new byte[] {1, 2, 3});
        assertEquals(3, array.size());
        assertEquals(1, array.pop());
        assertEquals(2, array.pop());
        assertEquals(3, array.pop());

        // The case that occurs when a segmented message is assembled onto a first segment that has no data.
        ByteQueue assembly = new ByteQueue(new byte[0]);
        assembly.push(new ByteQueue(new byte[] {0}));
        assertEquals(1, assembly.size());
        assertEquals(0, assembly.pop());

        ByteQueue hex = new ByteQueue("");
        hex.push("0102");
        assertEquals(2, hex.size());
        assertEquals(1, hex.pop());
        assertEquals(2, hex.pop());
    }

    @Test
    public void expandAPartiallyFilledWrappedQueue() {
        ByteQueue queue = new ByteQueue(4);
        queue.push(new byte[] {1, 2, 3});
        queue.pop(2);
        queue.push(new byte[] {4, 5});
        // Three octets are held, wrapped, with room for one. This push needs room for two.
        queue.push(new byte[] {6, 7});

        assertEquals(5, queue.size());
        for (int i = 3; i <= 7; i++)
            assertEquals(i, queue.pop());
    }

    @Test
    public void expandBeyondTheDefaultSize() {
        ByteQueue queue = new ByteQueue();
        byte[] data = new byte[1500];
        for (int i = 0; i < data.length; i++)
            data[i] = (byte) i;

        // Leave one octet in the queue so that the expansions start from a head position that is not zero.
        queue.push(new byte[] {9, 9, 9});
        queue.pop(2);
        for (int i = 0; i < data.length; i += 100)
            queue.push(data, i, 100);

        assertEquals(data.length + 1, queue.size());
        assertEquals(9, queue.pop());
        for (int i = 0; i < data.length; i++)
            assertEquals(data[i], queue.pop());
    }
}
