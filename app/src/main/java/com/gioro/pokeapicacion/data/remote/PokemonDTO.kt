package com.gioro.pokeapicacion.data.remote

import com.gioro.pokeapicacion.data.local.entity.Ability
import com.gioro.pokeapicacion.data.local.entity.Color
import com.gioro.pokeapicacion.data.local.entity.Pokemon
import com.gioro.pokeapicacion.data.local.entity.Type
import com.google.gson.annotations.SerializedName


data class PokemonDetailDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("height") val height: Int,
    @SerializedName("weight") val weight: Int,
    @SerializedName("sprites") val sprites: Sprites,
    @SerializedName("types") val types: List<TypeSlot>,
    @SerializedName("abilities") val abilities: List<AbilitySlot>
)


data class PokemonSpeciesDTO(
    @SerializedName("color") val color: NamedApiResource?,
    @SerializedName("habitat") val habitat: NamedApiResource?,
    @SerializedName("evolves_from_species") val evolvesFrom: NamedApiResource?,
    @SerializedName("flavor_text_entries") val flavorTextEntries: List<FlavorTextEntry>
)

data class FlavorTextEntry(
    @SerializedName("flavor_text") val flavorText: String,
    @SerializedName("language") val language: NamedApiResource,
    @SerializedName("version") val version: NamedApiResource
)

data class NamedApiResource(
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String
)

data class AbilitySlot(
    @SerializedName("ability") val ability: NamedApiResource,
    @SerializedName("is_hidden") val isHidden: Boolean,
    @SerializedName("slot") val slot: Int
)

data class TypeSlot(
    @SerializedName("slot") val slot: Int,
    @SerializedName("type") val type: NamedApiResource
)

data class Sprites(
    @SerializedName("front_default") val front_default: String?,
    @SerializedName("other") val other: OtherSprites?
)

data class OtherSprites(
    @SerializedName("official-artwork") val officialArtwork: OfficialArtwork?
)

data class OfficialArtwork(
    @SerializedName("front_default") val front_default: String?
)

data class PokemonRemoteData(
    val pokemon: Pokemon,
    val color: Color?,
    val types: List<Type>,
    val abilities: List<Ability>,
)