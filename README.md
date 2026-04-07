# TwistMyCraft

TwistMyCraft is a Fabric mod that adds a rotating challenge system for Minecraft, plus optional streamer features.

## Features

- **Challenge timer:** challenges roll on an interval controlled by the `challengeInterval` gamerule.
- **30+ challenges:** a mix of gameplay twists and visual effects (shaders and post-processing).
- **In-game overlay:** shows active challenges and timing on the HUD.
- **Streamer chat overlay (optional):** show Twitch and YouTube chat messages in-game.
- **Viewer commands (optional):** allow chat commands to trigger in-game effects.

## How to use

### Challenge controls

- Set the interval in seconds with the gamerule: `challengeInterval`
- Server command: `/tmc`
  - `/tmc start`, `/tmc stop`, `/tmc pause`, `/tmc resume`
  - `/tmc challenge <challenge_id|random>`

### Streamer config screen

You can open the streamer config from the Minecraft options menu via the **Streamer** button.

If you use ModMenu, TwistMyCraft also registers a ModMenu config screen, but ModMenu is optional.

## Configuration files

- **Client:** `config/twistmycraft_client.json`
  - Controls which Twitch/YouTube sources show up in the on-screen chat overlay.
  - In singleplayer, the **Commands** toggle also controls whether viewer commands are allowed.
- **Dedicated server:** `config/twistmycraft_server.json`
  - `enableStreamerMode` gates viewer commands entirely.
  - `commandSources` lists which sources are allowed to run viewer commands.

## Credits

- Mod icon is based on **Tabler Icons** ([MIT License](https://github.com/tabler/tabler-icons/blob/main/LICENSE))

## Links

- [Source](https://github.com/YeahAkis/TwistMyCraft)
- [Discord](https://discord.gg/MgtYAgH7BD)
- Donate:
  - [PayPal](https://paypal.me/yeahakis)
  - [Ko-Fi](https://ko-fi.com/yeahakis)

