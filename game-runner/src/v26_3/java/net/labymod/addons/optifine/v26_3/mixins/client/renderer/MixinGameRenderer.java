/*
* This library is free software; you can redistribute it and/or
* modify it under the terms of the GNU Lesser General Public
* License as published by the Free Software Foundation; either
* version 2.1 of the License, or (at your option) any later version.
*
* This library is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
* Lesser General Public License for more details.
*
* You should have received a copy of the GNU Lesser General Public
* License along with this library; if not, write to the Free Software
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301  USA
*/
package net.labymod.addons.optifine.v26_3.mixins.client.renderer;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.labymod.api.mixin.condition.RequiresMod;
import net.labymod.api.thirdparty.optifine.OptiFine;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.optifine.Config;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@RequiresMod(OptiFine.ID)
@Mixin(GameRenderer.class)
public class MixinGameRenderer {

  // OptiFine skips the level in render() while resources reload, but by then extract() has already
  // taken the newly loaded chunks out of the chunk cache. They never reach the occlusion graph, so
  // the terrain stays invisible. Skipping the level in extract() keeps them for the next frame.
  @WrapOperation(
      method = "extract",
      at = @At(
          value = "FIELD",
          target = "Lnet/minecraft/client/renderer/state/GameRenderState;shouldRenderLevel:Z",
          opcode = Opcodes.PUTFIELD
      )
  )
  private void optifine$skipLevelWhileReloading(
      GameRenderState state,
      boolean shouldRenderLevel,
      Operation<Void> original
  ) {
    original.call(state, shouldRenderLevel && !Config.isReloadingResources());
  }
}
