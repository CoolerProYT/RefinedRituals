package com.coolerpromc.refinedrituals.ritual;

import com.coolerpromc.refinedrituals.util.CodecHelper;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public record RitualProfile(Mode mode, BlockFilter core, List<ContainerGroup> groups, CoreInput coreInput, List<Activation> activations, Collect collect, Optional<WorldTransform> transform, int timeout, int priority) {
    public static final Codec<RitualProfile> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            CodecHelper.enumCodec(Mode.class).optionalFieldOf("mode", Mode.ALTAR).forGetter(RitualProfile::mode),
            BlockFilter.CODEC.fieldOf("core").forGetter(RitualProfile::core),
            ContainerGroup.CODEC.listOf().optionalFieldOf("groups", List.of()).forGetter(RitualProfile::groups),
            CoreInput.CODEC.optionalFieldOf("core_input", CoreInput.DEFAULT).forGetter(RitualProfile::coreInput),
            Activation.CODEC.listOf().optionalFieldOf("activations", List.of()).forGetter(RitualProfile::activations),
            Collect.CODEC.optionalFieldOf("collect", Collect.DEFAULT).forGetter(RitualProfile::collect),
            WorldTransform.CODEC.optionalFieldOf("transform").forGetter(RitualProfile::transform),
            Codec.intRange(20, 720000).optionalFieldOf("timeout", 1200).forGetter(RitualProfile::timeout),
            Codec.INT.optionalFieldOf("priority", 0).forGetter(RitualProfile::priority)
    ).apply(instance, RitualProfile::new));

    public boolean usesFakePlayer() {
        return this.coreInput.access() != Access.HANDLER || this.groups.stream().anyMatch(group -> group.access() != Access.HANDLER);
    }

    public record ContainerGroup(BlockFilter blocks, List<BlockPos> offsets, Optional<BlockPos> radius, Fill fill, int slot, Access access) {
        public static final Codec<ContainerGroup> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockFilter.CODEC.fieldOf("blocks").forGetter(ContainerGroup::blocks),
                BlockPos.CODEC.listOf().optionalFieldOf("offsets", List.of()).forGetter(ContainerGroup::offsets),
                BlockPos.CODEC.optionalFieldOf("radius").forGetter(ContainerGroup::radius),
                CodecHelper.enumCodec(Fill.class).optionalFieldOf("fill", Fill.ONE_EACH).forGetter(ContainerGroup::fill),
                Codec.INT.optionalFieldOf("slot", -1).forGetter(ContainerGroup::slot),
                CodecHelper.enumCodec(Access.class).optionalFieldOf("access", Access.HANDLER).forGetter(ContainerGroup::access)
        ).apply(instance, ContainerGroup::new));
    }

    public record CoreInput(Select select, Optional<ItemFilter> match, Optional<RecipeLink> recipe, Select fallback, int slot, boolean simulate, Access access, List<String> fluids, boolean wholeStack, Optional<ItemFilter> extraItems) {
        public static final CoreInput DEFAULT = new CoreInput(Select.FIRST, Optional.empty(), Optional.empty(), Select.FIRST, -1, true, Access.HANDLER, List.of(), false, Optional.empty());

        public static final Codec<CoreInput> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                CodecHelper.enumCodec(Select.class).optionalFieldOf("select", Select.FIRST).forGetter(CoreInput::select),
                ItemFilter.CODEC.optionalFieldOf("match").forGetter(CoreInput::match),
                RecipeLink.CODEC.optionalFieldOf("recipe").forGetter(CoreInput::recipe),
                CodecHelper.enumCodec(Select.class).optionalFieldOf("fallback", Select.FIRST).forGetter(CoreInput::fallback),
                Codec.INT.optionalFieldOf("slot", -1).forGetter(CoreInput::slot),
                Codec.BOOL.optionalFieldOf("simulate", true).forGetter(CoreInput::simulate),
                CodecHelper.enumCodec(Access.class).optionalFieldOf("access", Access.HANDLER).forGetter(CoreInput::access),
                CodecHelper.STRING_OR_LIST.optionalFieldOf("fluids", List.of()).forGetter(CoreInput::fluids),
                Codec.BOOL.optionalFieldOf("whole_stack", false).forGetter(CoreInput::wholeStack),
                ItemFilter.CODEC.optionalFieldOf("extra_items").forGetter(CoreInput::extraItems)
        ).apply(instance, CoreInput::new));

        public boolean acceptsFluid(Fluid fluid) {
            for (String entry : this.fluids) {
                ResourceLocation id = ResourceLocation.tryParse(entry.startsWith("#") ? entry.substring(1) : entry);
                if (id != null && (entry.startsWith("#") ? BuiltInRegistries.FLUID.wrapAsHolder(fluid).is(TagKey.create(Registries.FLUID, id)) : BuiltInRegistries.FLUID.getKey(fluid).equals(id))) {
                    return true;
                }
            }
            return false;
        }
    }

    public record RecipeLink(ResourceLocation type, String field, Optional<String> resultField, boolean multiple) {
        public static final Codec<RecipeLink> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("type").forGetter(RecipeLink::type),
                Codec.STRING.fieldOf("field").forGetter(RecipeLink::field),
                Codec.STRING.optionalFieldOf("result_field").forGetter(RecipeLink::resultField),
                Codec.BOOL.optionalFieldOf("multiple", false).forGetter(RecipeLink::multiple)
        ).apply(instance, RecipeLink::new));
    }

    public record Activation(ActivationType type, Optional<ItemFilter> item, Source source, Click click, boolean sneak, Map<String, String> whenState, List<String> whenData, int delay, boolean repeat, int interval) {
        public static final Codec<Activation> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                CodecHelper.enumCodec(ActivationType.class).fieldOf("type").forGetter(Activation::type),
                ItemFilter.CODEC.optionalFieldOf("item").forGetter(Activation::item),
                CodecHelper.enumCodec(Source.class).optionalFieldOf("source", Source.VIRTUAL).forGetter(Activation::source),
                CodecHelper.enumCodec(Click.class).optionalFieldOf("click", Click.ITEM).forGetter(Activation::click),
                Codec.BOOL.optionalFieldOf("sneak", false).forGetter(Activation::sneak),
                Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("when_state", Map.of()).forGetter(Activation::whenState),
                CodecHelper.STRING_OR_LIST.optionalFieldOf("when_data", List.of()).forGetter(Activation::whenData),
                Codec.intRange(0, 72000).optionalFieldOf("delay", 0).forGetter(Activation::delay),
                Codec.BOOL.optionalFieldOf("repeat", false).forGetter(Activation::repeat),
                Codec.intRange(0, 72000).optionalFieldOf("interval", 0).forGetter(Activation::interval)
        ).apply(instance, Activation::new));
    }

    public record Collect(boolean core, boolean leftovers, int itemEntityRadius, Optional<ContainerGroup> containers, int recoveryTime) {
        public static final Collect DEFAULT = new Collect(true, true, 0, Optional.empty(), 60);

        public static final Codec<Collect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("core", true).forGetter(Collect::core),
                Codec.BOOL.optionalFieldOf("leftovers", true).forGetter(Collect::leftovers),
                Codec.intRange(0, 16).optionalFieldOf("item_entity_radius", 0).forGetter(Collect::itemEntityRadius),
                ContainerGroup.CODEC.optionalFieldOf("containers").forGetter(Collect::containers),
                Codec.intRange(0, 72000).optionalFieldOf("recovery_time", 60).forGetter(Collect::recoveryTime)
        ).apply(instance, Collect::new));
    }

    public record WorldTransform(List<Direction> faces, Harvest harvest, Optional<ItemFilter> tool, Map<String, String> requiredCoreState) {
        public static final Codec<WorldTransform> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Direction.CODEC.listOf().optionalFieldOf("faces", List.of(Direction.values())).forGetter(WorldTransform::faces),
                CodecHelper.enumCodec(Harvest.class).optionalFieldOf("harvest", Harvest.AUTO).forGetter(WorldTransform::harvest),
                ItemFilter.CODEC.optionalFieldOf("tool").forGetter(WorldTransform::tool),
                Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("require_core_state", Map.of()).forGetter(WorldTransform::requiredCoreState)
        ).apply(instance, WorldTransform::new));
    }

    public enum Mode {
        ALTAR,
        WORLD_TRANSFORM
    }

    public enum Fill {
        ONE_EACH,
        STACK
    }

    public enum Select {
        FIRST,
        LAST,
        MATCH,
        RECIPE,
        ALL,
        NONE,
        REFUSE
    }

    public enum Access {
        HANDLER,
        CLICK,
        MENU
    }

    public enum ActivationType {
        USE_ITEM,
        DROP_ITEM,
        REDSTONE
    }

    public enum Source {
        VIRTUAL,
        INPUTS,
        NETWORK
    }

    public enum Click {
        ITEM,
        BLOCK,
        PLACE,
        FULL
    }

    public enum Harvest {
        AUTO,
        BLOCK_ITEM,
        DROPS
    }
}
