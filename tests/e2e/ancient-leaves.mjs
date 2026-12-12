const { scenario, command, camera, screenshot } = await import(process.env.HARNESS_E2E_LIB);

await scenario(async ({ clients }) => {
  const client = clients[0];

  // Spectator hides the hotbar and hand, and frozen random ticks keep the
  // golden stage and the decayed leaves stable while the scene is captured.
  await command(client, 'gamemode spectator');
  await new Promise(resolve => setTimeout(resolve, 1000));
  await command(client, 'gamerule doDaylightCycle false');
  await command(client, 'gamerule doWeatherCycle false');
  await command(client, 'gamerule randomTickSpeed 0');
  await command(client, 'time set day');
  await command(client, 'weather clear');

  await camera(client, { x: 0.5, y: 202.6, z: 9.0, yaw: 180, pitch: 5 });
  await command(client, 'fill -8 195 -8 8 209 9 minecraft:air');
  await command(client, 'fill -8 199 -8 8 199 8 minecraft:stone');
  await command(client, 'fill -8 200 0 8 204 0 minecraft:air');
  await command(client, 'fill -8 200 -2 8 205 -2 minecraft:stone');

  for (let x = -4; x <= 2; x++) {
    await command(client, `setblock ${x} 200 -1 tfaura:wood/log/ancient[axis=y]`);
  }

  await command(client, 'setblock -4 200 0 tfaura:wood/leaves/ancient[persistent=true]');
  for (let stage = 0; stage <= 3; stage++) {
    await command(client, `setblock ${-3 + stage} 200 0 tfaura:wood/leaves/golden[stage=${stage},persistent=true]`);
  }
  await command(client, 'setblock 1 200 0 tfaura:wood/leaves/decayed[persistent=true]');
  await command(client, 'setblock 2 200 0 minecraft:stone');

  const items = [
    ['ancient', 'wood/leaves/ancient', -3],
    ['golden', 'wood/leaves/golden', -1],
    ['decayed', 'wood/leaves/decayed', 1],
  ];
  for (const [label, path, x] of items) {
    await command(client,
      `summon minecraft:item_frame ${x} 203 -1 {Facing:3b,Fixed:1b,ItemRotation:0b,Item:{id:"tfaura:${path}",count:1},Tags:["leaf_item_${label}"]}`);
  }

  await new Promise(resolve => setTimeout(resolve, 3000));
  screenshot(client, 'AC-F002-003', 'stages-and-transparency');

  // A stage 3 cluster raises the chance that animateTick particles are alive
  // in the capture while keeping the block state deterministic.
  await command(client, 'fill -2 200 0 2 203 0 minecraft:air');
  for (let x = -1; x <= 1; x++) {
    for (let y = 200; y <= 202; y++) {
      await command(client, `setblock ${x} ${y} 0 tfaura:wood/leaves/golden[stage=3,persistent=true]`);
    }
  }

  await camera(client, { x: 0.5, y: 201.9, z: 4.0, yaw: 180, pitch: 8 });
  await new Promise(resolve => setTimeout(resolve, 5000));
  screenshot(client, 'AC-F002-003', 'stage-3-particles');
});
