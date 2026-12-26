/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2021, TeamAppliedEnergistics, All rights reserved.
 *
 * Applied Energistics 2 is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Applied Energistics 2 is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Applied Energistics 2.  If not, see <http://www.gnu.org/licenses/lgpl>.
 */

package guideme.internal.util;

import guideme.internal.platform.ClientServices;
import guideme.internal.platform.services.IClientPlatformHelper.FluidAppearance;
import net.minecraft.world.level.material.Fluid;

/**
 * Creates a {@link Blitter} to draw fluids into the user interface.
 */
public final class FluidBlitter {

    private FluidBlitter() {
    }

    public static Blitter create(Fluid fluid) {
        return create(ClientServices.CLIENT.getFluidAppearance(fluid));
    }

    public static Blitter create(FluidAppearance appearance) {
        return Blitter.sprite(appearance.sprite())
                .colorRgb(appearance.tintColor())
                // Most fluid texture have transparency, but we want an opaque slot
                .blending(false);
    }

}
