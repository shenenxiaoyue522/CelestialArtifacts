package com.xiaoyue.celestial_artifacts.content.curios.back;

import com.xiaoyue.celestial_artifacts.content.core.effect.EffectFacet;
import com.xiaoyue.celestial_artifacts.content.core.modular.TextFacet;
import com.xiaoyue.celestial_artifacts.content.core.token.BaseTickingToken;
import com.xiaoyue.celestial_artifacts.content.core.token.CAAttackToken;
import com.xiaoyue.celestial_artifacts.content.core.token.TokenFacet;
import com.xiaoyue.celestial_artifacts.data.CALang;
import com.xiaoyue.celestial_artifacts.data.CAModConfig;
import com.xiaoyue.celestial_core.register.CCEffects;
import dev.xkmc.l2damagetracker.contents.attack.AttackCache;
import dev.xkmc.l2damagetracker.contents.attack.DamageModifier;
import dev.xkmc.l2library.capability.conditionals.NetworkSensitiveToken;
import dev.xkmc.l2serial.serialization.SerialClass;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@SerialClass
public class DawnScabbard extends BaseTickingToken implements NetworkSensitiveToken<DawnScabbard>, CAAttackToken {

	public static final TokenFacet<DawnScabbard> TOKEN = new TokenFacet<>("dawn_scabbard", DawnScabbard::new);

	@SerialClass.SerialField
	public int dawn;

	private static int interval() {
		return CAModConfig.COMMON.back.dawnScabbardInterval.get();
	}

	private static double atk() {
		return CAModConfig.COMMON.back.dawnScabbardAttack.get();
	}

	private static int maxStack() {
		return CAModConfig.COMMON.back.dawnScabbardMaxStack.get();
	}

	private static int bladeDuration() {
		return CAModConfig.COMMON.back.dawnScabbardBladeDuration.get();
	}

	@Override
	public void onPlayerHurtTarget(Player player, AttackCache cache) {
		if (!CAAttackToken.isMelee(cache)) return;
		if (dawn > 0) {
			cache.addHurtModifier(DamageModifier.multTotal((float) (1 + dawn * atk())));
		}
	}

	@Override
	public void onPlayerDamageTargetFinal(Player player, AttackCache cache) {
		if (!CAAttackToken.isMelee(cache)) return;
		if (dawn <= 0) return;
		dawn = 0;
		player.addEffect(new MobEffectInstance(CCEffects.BLADE_MODIFIER.get(), bladeDuration() * 20, 0));
		if (player instanceof ServerPlayer sp)
			sync(TOKEN.getKey(), this, sp);
	}

	@Override
	protected void removeImpl(Player player) {

	}

	@Override
	protected void tickImpl(Player player) {
		if (!(player instanceof ServerPlayer sp)) return;
		if (player.tickCount % (interval() * 20) == 0) {
			if (dawn < maxStack()) {
				dawn++;
				sync(TOKEN.getKey(), this, sp);
			}
		}
	}

	@Override
	public void addText(@Nullable Level level, List<Component> list) {
		list.add(TextFacet.wrap(CALang.Back.DAWN_0.get(TextFacet.num(interval()))));
		list.add(TextFacet.wrap(CALang.Back.DAWN_1.get(TextFacet.perc(atk()))));
		list.add(TextFacet.wrap(CALang.Back.DAWN_2.get(EffectFacet.getDesc(new MobEffectInstance(CCEffects.BLADE_MODIFIER.get(), bladeDuration())))));
		list.add(TextFacet.wrap(CALang.Back.DAWN_3.get(TextFacet.num(dawn), TextFacet.num(maxStack())).withStyle(ChatFormatting.YELLOW)));
	}

	@Override
	public void onSync(@Nullable DawnScabbard old, Player player) {

	}
}
