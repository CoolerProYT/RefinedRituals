package com.coolerpromc.refinedrituals.ritual;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DataPackRegistriesHooks;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class RitualRecipeHelper {
    private static final List<String> INGREDIENT_KEYS = List.of("ingredient", "item", "input");
    private static final List<String> RESULT_KEYS = List.of("id", "item");

    private static final Map<String, CachedRecipes> RECIPE_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Optional<Method>> CODEC_METHOD_CACHE = new ConcurrentHashMap<>();

    public static int findCoreInput(ServerLevel level, RitualProfile.RecipeLink recipeLink, List<ItemStack> inputs, ItemStack output) {
        List<Integer> indexes = findCoreInputs(level, recipeLink, inputs, output);
        return indexes.isEmpty() ? -1 : indexes.getFirst();
    }

    public static List<Integer> findCoreInputs(ServerLevel level, RitualProfile.RecipeLink recipeLink, List<ItemStack> inputs, ItemStack output) {
        List<RitualRecipe> recipes = getRecipes(level, recipeLink);
        Identifier outputId = BuiltInRegistries.ITEM.getKey(output.getItem());

        for (RitualRecipe recipe : recipes) {
            if (recipe.result().isPresent() && recipe.result().get().equals(outputId)) {
                List<Integer> indexes = findMatchingInputs(recipe.coreIngredients(), inputs);
                if (!indexes.isEmpty()) {
                    return indexes;
                }
            }
        }

        if (recipeLink.resultField().isEmpty()) {
            for (RitualRecipe recipe : recipes) {
                List<Integer> indexes = findMatchingInputs(recipe.coreIngredients(), inputs);
                if (!indexes.isEmpty()) {
                    return indexes;
                }
            }
        }
        return List.of();
    }

    private static List<Integer> findMatchingInputs(List<Ingredient> ingredients, List<ItemStack> inputs) {
        List<Integer> indexes = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            int index = findMatchingInput(ingredient, inputs, indexes);
            if (index < 0) {
                return List.of();
            }
            indexes.add(index);
        }
        return indexes;
    }

    private static int findMatchingInput(Ingredient ingredient, List<ItemStack> inputs, List<Integer> usedIndexes) {
        for (int i = 0; i < inputs.size(); i++) {
            if (ingredient.test(inputs.get(i)) && Collections.frequency(usedIndexes, i) < inputs.get(i).getCount()) {
                return i;
            }
        }
        return -1;
    }

    private static List<RitualRecipe> getRecipes(ServerLevel level, RitualProfile.RecipeLink recipeLink) {
        RecipeMap recipeMap = level.recipeAccess().recipeMap();
        String key = recipeLink.type() + "|" + recipeLink.field() + "|" + recipeLink.resultField().orElse("") + "|" + recipeLink.multiple();
        CachedRecipes cachedRecipes = RECIPE_CACHE.get(key);
        if (cachedRecipes != null && cachedRecipes.recipeMap() == recipeMap) {
            return cachedRecipes.recipes();
        }

        List<RitualRecipe> recipes = loadRecipes(level, recipeMap, recipeLink);
        RECIPE_CACHE.put(key, new CachedRecipes(recipeMap, recipes));
        return recipes;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<RitualRecipe> loadRecipes(ServerLevel level, RecipeMap recipeMap, RitualProfile.RecipeLink recipeLink) {
        List<RitualRecipe> recipes = new ArrayList<>();
        Optional<RecipeType<?>> recipeType = BuiltInRegistries.RECIPE_TYPE.getOptional(recipeLink.type());
        DynamicOps<JsonElement> ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        if (recipeType.isEmpty()) {
            return loadDatapackRecipes(level, recipeLink, ops);
        }

        Collection<RecipeHolder<?>> recipeHolders = recipeMap.byType((RecipeType) recipeType.get());
        for (RecipeHolder<?> recipeHolder : recipeHolders) {
            try {
                RitualRecipe recipe = loadRecipe(encodeRecipe(recipeHolder.value(), ops), recipeLink, ops);
                if (recipe != null) {
                    recipes.add(recipe);
                }
            } catch (RuntimeException e) {
                RefinedRituals.LOGGER.debug("Failed to read recipe {}", recipeHolder.id());
            }
        }

        if (recipes.size() < recipeHolders.size()) {
            RefinedRituals.LOGGER.debug("Could not read {} of {} recipes of type {}", recipeHolders.size() - recipes.size(), recipeHolders.size(), recipeLink.type());
        }
        return recipes;
    }

    private static List<RitualRecipe> loadDatapackRecipes(ServerLevel level, RitualProfile.RecipeLink recipeLink, DynamicOps<JsonElement> ops) {
        for (RegistryDataLoader.RegistryData<?> registryData : DataPackRegistriesHooks.getDataPackRegistries()) {
            if (registryData.key().identifier().equals(recipeLink.type())) {
                return loadDatapackRecipes(level, registryData, recipeLink, ops);
            }
        }
        RefinedRituals.LOGGER.warn("Unknown recipe type {} in a ritual profile", recipeLink.type());
        return List.of();
    }

    private static <T> List<RitualRecipe> loadDatapackRecipes(ServerLevel level, RegistryDataLoader.RegistryData<T> registryData, RitualProfile.RecipeLink recipeLink, DynamicOps<JsonElement> ops) {
        List<RitualRecipe> recipes = new ArrayList<>();
        for (T value : level.registryAccess().lookupOrThrow(registryData.key())) {
            RitualRecipe recipe = loadRecipe(registryData.elementCodec().encodeStart(ops, value).result().orElse(null), recipeLink, ops);
            if (recipe != null) {
                recipes.add(recipe);
            }
        }
        return recipes;
    }

    private static @Nullable RitualRecipe loadRecipe(@Nullable JsonElement json, RitualProfile.RecipeLink recipeLink, DynamicOps<JsonElement> ops) {
        if (json == null || !json.isJsonObject()) {
            return null;
        }

        JsonObject jsonObject = json.getAsJsonObject();
        if (!jsonObject.has(recipeLink.field())) {
            return null;
        }

        List<Ingredient> coreIngredients = new ArrayList<>();
        JsonElement field = jsonObject.get(recipeLink.field());
        for (JsonElement element : recipeLink.multiple() && field.isJsonArray() ? field.getAsJsonArray().asList() : List.of(field)) {
            Optional<Ingredient> coreIngredient = parseIngredient(element, ops);
            if (coreIngredient.isEmpty()) {
                return null;
            }
            coreIngredients.add(coreIngredient.get());
        }

        Optional<Identifier> result = recipeLink.resultField().map(path -> getElement(jsonObject, path)).flatMap(RitualRecipeHelper::parseItemId);
        return new RitualRecipe(result, coreIngredients);
    }

    private static @Nullable JsonElement getElement(JsonObject jsonObject, String path) {
        JsonElement element = jsonObject;
        for (String key : path.split("\\.")) {
            if (element == null || !element.isJsonObject()) {
                return null;
            }
            element = element.getAsJsonObject().get(key);
        }
        return element;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static @Nullable JsonElement encodeRecipe(Recipe<?> recipe, DynamicOps<JsonElement> ops) {
        RecipeSerializer<?> serializer = recipe.getSerializer();
        Optional<Method> codecMethod = CODEC_METHOD_CACHE.computeIfAbsent(serializer.getClass(), RitualRecipeHelper::findCodecMethod);
        if (codecMethod.isEmpty()) {
            return null;
        }

        try {
            MapCodec codec = (MapCodec) codecMethod.get().invoke(serializer);
            return (JsonElement) codec.codec().encodeStart(ops, recipe).result().orElse(null);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static Optional<Method> findCodecMethod(Class<?> serializerClass) {
        for (Class<?> clazz = serializerClass; clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            for (Method method : clazz.getDeclaredMethods()) {
                if (method.getParameterCount() != 0 || !MapCodec.class.isAssignableFrom(method.getReturnType()) || Modifier.isStatic(method.getModifiers())) continue;

                try {
                    method.setAccessible(true);
                    return Optional.of(method);
                } catch (RuntimeException e) {
                    RefinedRituals.LOGGER.debug("Cannot access codec of {}", clazz.getName());
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<Ingredient> parseIngredient(JsonElement json, DynamicOps<JsonElement> ops) {
        Optional<Ingredient> ingredient = Ingredient.CODEC.parse(ops, json).result();
        if (ingredient.isPresent() || !json.isJsonObject()) {
            return ingredient;
        }

        JsonObject jsonObject = json.getAsJsonObject();
        for (String key : INGREDIENT_KEYS) {
            if (jsonObject.has(key)) {
                Optional<Ingredient> nestedIngredient = Ingredient.CODEC.parse(ops, jsonObject.get(key)).result();
                if (nestedIngredient.isPresent()) {
                    return nestedIngredient;
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<Identifier> parseItemId(JsonElement json) {
        if (json.isJsonPrimitive()) {
            return Optional.ofNullable(Identifier.tryParse(json.getAsString()));
        }

        if (json.isJsonObject()) {
            JsonObject jsonObject = json.getAsJsonObject();
            for (String key : RESULT_KEYS) {
                if (jsonObject.has(key) && jsonObject.get(key).isJsonPrimitive()) {
                    return Optional.ofNullable(Identifier.tryParse(jsonObject.get(key).getAsString()));
                }
            }
        }
        return Optional.empty();
    }

    private record RitualRecipe(Optional<Identifier> result, List<Ingredient> coreIngredients) {
    }

    private record CachedRecipes(RecipeMap recipeMap, List<RitualRecipe> recipes) {
    }
}
