# Changelog

All notable changes to this project are documented here.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [0.5.0-beta] - 2027-01-01

### Added
- **Combos**: some pairs of handicaps now react to each other. When you get both, a combo is announced a few seconds after the handicap announcement, with its own sound and color. Combo work with Handicap's own handicaps too.
  - Some combos give the pair a new effect.
  - Others cancel handicaps that contradict each other.
  - Combos come and go with their handicaps, and aren't announced again when you rejoin.
- 9 combos:
  - **Zero Sum**: Featherweight + Heavyweight cancel each other out.
  - **Silence**: Deaf turn off Hyperacusis.
  - **Firestarters**: Pyromania + Pyrophobia. Starting a fire makes you panic: you flinch away from it and get nauseous.
  - **Homeostasis**: Fast Metabolism + Slow Metabolism cancel each other out.
  - **Average Height**: Short turns off Gigantism.
  - **Deep Sleep**: Heavy Sleeper turns off Night Terrors.
  - **Out Cold**: with Heavy Sleeper, players can no longer slap you awake from Narcolepsy.
  - **Finders Keepers**: Kleptomania turns off Compulsive Gifting.
  - **Numb Legs**: Paraplegia turns off Restless Legs.
- **Multiplayer setting** in Handicap's setting screen. It controls whether handicaps that need other players can be rolled.
  - It starts **Off** in a new single player world and **On** on a dedicated server.
  - It turns itself on the first time a second player joins.
  - Clicking it yourself turns off the automatic switching.
  - It only affects random rolls; `/handicap give` still gives you any handicap

### Changed
- Now required **Minecraft 26.4.1** (was 26.4).
- Now requires **Handicap 1.10.0** (was 1.9.0). Handicap now syncs any number of handicaps, so the addon's own syncing for the handicaps past 128 was removed, along with the 192 limit.
- **Conjoined**: the rope now only pulls when it's actually stretched tight. A slack or sagging rope no longer pulls you. Around corners, the pull.l comes form the corner and your partner is pulled along their own side of the rope.

### Fixed
- **Bipolarity**: refused food no longer blocks eating in other phases, and the refusal message shows again.
- Multiplayer handicaps are no longer rolled in single player (see the Multiplayer setting).

### Known issues
- The translations follow Minecraft's language. If a language is forced in Handicap's settings (instead of Auto), this addon's handicaps stay in Minecraft's language.
- Conjoined: when the rope is caught on a block, the visible rope doesn't slide around corner, so one side can still lock slack while it pulls.
- NeoForge for Minecraft 26.4 is still in beta, so the NeoForge version may break on NeoForge updates.

## [0.4.0-beta] - 2026-12-18

### Added
- **NeoForge** support. The addon now ships as two jars: `handicap_extras-fabric` (Fabric and Quilt) and `handicap_extras-neoforge`.
- **Quilt** support, using the Fabric jar.

### Changed
- Now requires **Minecraft 26.4** (was 26.3).
- Now requires **Handicap 1.9.0** (was 1.8.0).
- The code is split into a shared module and one small module per loader, so both loaders get the same handicaps and fixes at the same time.
- Addon data (limbs lost to Cannibalism, Metabolism progress) is now saved with the world instead of through Fabric-only storage.

### Known issues
- The translations follow Minecraft's language. If a language is forced in Handicap's settings (instead of Auto), this addon's handicaps stay in Minecraft's language.
- Some multiplayer handicaps can still be rolled in single player, where they do nothing.
- With Bipolarity, refused food still keeps showing you are eating and doesn't cancel the animation.
- NeoForge for Minecraft 26.4 is still in beta, so the NeoForge version may break on NeoForge updates.

## [0.3.0-beta] - 2026-12-08

### Added
- Added the translation for French, Spanish, and Brazilian Portuguese for all the addon's handicaps.

### Changed
- Now requires **Handicap 1.8.0** (was 1.7.0).
- Updated the HandicapsMixin to fit the new model.

### Known issues
- The translations follow Minecraft's language. If a language is forced in Handicap's settings (instead of Auto), this addon's handicaps stay in Minecraft's language.
- Some multiplayer handicaps can still be rolled in single player, where they do nothing.
- With Bipolarity, refused food still keeps showing you are eating and doesn't cancel the animation.

## [0.2.0-beta] - 2026-12-08

### Changed
- Now required **Handicap 1.7.0** (was 1.6.0).
- Raised the handicap limit from 128 to 192. Handicap only sync 128 handicaps, so the addon now syncs the ones past that itself, and Handicap 1.7.0 plus this (131 handicaps) works.

## Know issues
- Handicap 1.8.0 isn't supported yet.
- Some multiplayer handicaps can still be rolled in singleplayer, where they do nothing or don't make sense.
- With Bipolarity, refused food still keeps showing you are eating and doesn't cancel the animation.

## [0.1.0-beta] - 2026-12-06

### Added
- Integration with Handicap 1.6.0: new handicaps are added to Handicap's handicap list, so they work with its commands, random rolls, timer, settings, saving and syncing.
- Server and client handicap framework with give/remove/tick lifecycle, cleanup on respawn and disconnect, and separate registries for each side.
- Shared client effect systems: camera shake, HUD overlays and gradual intensity ramps that several handicaps can use at once.
- Chat pipeline that lets several handicaps change the same message in order.
- Text effects that change how text looks on screen (menus, items, chat), applied once per piece of text and refreshed when a handicap starts or ends. The chat input stays readable.
- Rope physics for tethered players, with block collision, slack and tension.
- Startup check that stops the game with a clear error if the total number of handicaps goes over the 128 that Handicap can sync.
- 64 new handicaps:

#### Body
- **Gigantism**: you're 50% bigger, with more reach and step height, but you don't fit through normal doors.
- **Featherweight**: low gravity makes your jumps floaty and hard to control.
- **Heavyweight**: heavy gravity gives you short jumps and hard falls.
- **Bad Back**: the more you carry, the slower you move, and a full inventory weakens your jumps.
- **Restless Legs**: stand still for a few seconds and your legs move on their own, hopping you in a random direction. Sneaking only makes the hop smaller.
- **Heavy Handed**: your tools and weapons wear out twice as fast.
- **Anemia**: your health regenerates much more slowly.
- **Hemophilia**: getting hurt makes you bleed until you bandage yourself with paper or wool.
- **Fast Metabolism**: everything you do burns more hunger, and over an hour of play you grow smaller, quicker and weaker. Resets when you die.
- **Slow Metabolism**: everything you do burns less hunger, and over an hour of play you grow bigger, slower and stronger. Resets when you die.
- **Tapeworm**: food gives you half the saturation, starvation damage starts at 2 drumsticks, and at zero you starve twice as fast. Follows the difficulty's starvation limits.

#### Food
- **Hyperphagia**: you get hungry much faster.
- **Picky Eater**: eating the same food twice in a row barely feeds you and makes you sick.
- **Pica**: you crave things that aren't food.
- **Can't Feed Yourself**: you can't eat on your own; someone has to feed you.
- **Cannibalism**: every so often you crave people. During a craving you get hungry, weak and slow until you eat someone: sneak and hold right-click on a player or villager with an empty hand. Players you eat may lose a leg or their offhand until they respawn.

#### Senses
- **Photophobia**: bright light without a helmet slows and weakens you, and you squint.
- **Synesthesia**: you see sounds as colored, fading shapes, placed by where the sound came from and how loud it was. Explosions flash the screen.
- **Hyperacusis**: loud sounds like explosions, bells, anvils and thunder stun you for a moment.
- **Mirror Writing**: words look reversed to you.
- **Dyscalculia**: every number you see is wrong, and keeps changing.
- **No Sense of Direction**: compasses and directions lie to you.

#### Fears
- **Agoraphobia**: under the open sky you slow down and tremble.
- **Nyctophobia**: in the dark without a light in hand, you're slower and weaker.
- **Acrophobia**: near a big drop you slow down and tremble.
- **Aquaphobia**: in water you swim slower, hit weaker and panic.
- **Thalassophobia**: deep water fills you with dread: the screen darkens, your heart races, you swim slower and shapes pass beneath you. Weaker in a boat.
- **Bathophobia**: the deeper underground you go, the darker and shakier it gets, and the slower you dig.
- **Pyrophobia**: near fire, lava, lit furnaces or campfires you panic.
- **Ombrophobia**: being caught in the rain makes you panic.
- **Arachnophobia**: spiders and cobwebs make you slow, weak and shaky.
- **Alektorophobia**: chickens terrify you.
- **Hemophobia**: seeing another player get hurt makes you faint.
- **Haphephobia**: when anything bumps into you, you flinch away.
- **Hippopotomonstrosesquippedaliophobia**: long words on screen shiver and unsettle you.

#### Mind
- **Bipolarity**: your personality shifts every few minutes between normal, passive (you can't attack or use ranged weapons), aggressive (you lash out at whatever is nearby), vegetarian and carnivore, sometimes two at once. You only find out when you try.
- **Paranoia**: you see messages from your friends that they never sent.
- **Amnesia**: every time you die, you forget where your bed is.
- **Hoarding Disorder**: you can't bring yourself to put anything into storage.
- **Procrastination**: crafted and smelted items take a few seconds before you can collect them.
- **Pyromania**: while you hold a flint and steel or a fire charge, you sometimes use it without meaning to.
- **Echopraxia**: you copy the jumps and crouches of the nearest player, or the nearest mob if you're alone.
- **Stage Fright**: you fumble when someone is watching you.

#### Sleep
- **Night Terrors**: nightmares often wake you up before morning.
- **Heavy Sleeper**: you take ages to get out of bed, and nothing can wake you sooner.
- **Loud Snoring**: while you sleep, nobody near you can sleep.
- **Sleep Talking**: you reveal things while you sleep.

#### Speech and chat
- **Stutter**: your words sometimes come out stuttered.
- **Foreign Accent**: everything you say comes out in a strong accent.
- **Echolalia**: you sometimes repeat what others said.
- **Aphasia**: words in your messages get swapped for words others used.
- **Broken Telephone**: your messages only reach one random player.
- **Selective Mutism**: you can't speak with other players nearby.

#### Social and multiplayer
- **Separation Anxiety**: being away from other players and your own tamed pets slows you down and makes your view tremble.
- **Social Anxiety**: being around a group of players makes you slow, weak and shaky.
- **Sympathetic Pain**: when you see another player get hurt, you feel part of it.
- **Compulsive Gifting**: you sometimes throw your items at the nearest player.
- **Conjoined**: you're tied to another player by a rope you can't escape. Damage and visible effects are shared between you.
- **Contagious Cold**: you have a cold, and it spreads to players near you.
- **Germaphobia**: picking up items other players dropped makes you sick.

#### Environment
- **Sun Allergy**: direct sunlight sets you on fire unless you wear a helmet.
- **Hypothermia**: cold biomes freeze you unless you're near a fire or a friend.
- **Motion Sickness**: riding anything makes you nauseous and weak.
- **Allergy**: you're allergic to one random thing: being near it makes you sneeze, and staying close poisons you.

### Changed
- **Arthritis** (from Handicap): below full health you also can only eat, and you deal 60% less damage.
- **Narcolepsy** (from Handicap): other players can slap you awake while you're asleep.
- Every new handicap has a short, vague description in the style of Handicap's own, so players find out how it works by playing.

### Known issues
- Requires exactly Handicap 1.6.0. Handicap 1.7.0 adds 3 handicaps, which takes the total past the 128 that Handicap can sync, so the game refuses to start with it.
- Some multiplayer handicaps (Broken Telephone, Echolalia, Aphasia, Conjoined, Can't Feed Yourself, and others) can still be rolled in single player, where they do nothing or don't make sense.
- With Bipolarity, refused food still keeps showing you are eating and doesn't cancel the animation.