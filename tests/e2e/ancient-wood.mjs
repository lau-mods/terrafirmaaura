const { scenario, command, camera, screenshot } = await import(process.env.HARNESS_E2E_LIB);

const items = [
  'wood/log/ancient',
  'wood/stripped_log/ancient',
  'wood/wood/ancient',
  'wood/stripped_wood/ancient',
  'wood/planks/ancient',
  'wood/stairs/ancient',
  'wood/slab/ancient',
  'wood/fence/ancient',
  'wood/log_fence/ancient',
  'wood/fence_gate/ancient',
  'wood/leaves/ancient',
  'wood/sapling/ancient',
  'wood/lumber/ancient'
];

const shapes = [
  [-6, 'wood/log/ancient[axis=y]'],
  [-5, 'wood/leaves/ancient'],
  [-4, 'wood/stripped_log/ancient[axis=y]'],
  [-3, 'wood/wood/ancient[axis=y]'],
  [-2, 'wood/stripped_wood/ancient[axis=y]'],
  [-1, 'wood/planks/ancient'],
  [0, 'wood/stairs/ancient[facing=east,half=bottom,shape=straight]'],
  [1, 'wood/slab/ancient[type=bottom]'],
  [2, 'wood/fence/ancient'],
  [3, 'wood/fence/ancient'],
  [4, 'wood/fence_gate/ancient[facing=south,open=false]'],
  [5, 'wood/log_fence/ancient'],
  [6, 'wood/log_fence/ancient'],
  [7, 'wood/sapling/ancient']
];

await scenario(async ({ clients }) => {
  const client = clients[0];

  // Spectator keeps the player from falling while the scene is built and
  // removes the hotbar and hand that would cover the placed blocks.
  await command(client, 'gamemode spectator');
  await new Promise(resolve => setTimeout(resolve, 1000));
  await command(client, 'gamerule doDaylightCycle false');
  await command(client, 'gamerule doWeatherCycle false');
  await command(client, 'time set day');
  await command(client, 'weather clear');

  // Move first so the camera column is loaded before the floor is filled.
  await camera(client, { x: 1.0, y: 201.6, z: 12.0, yaw: 180, pitch: 10 });
  await command(client, 'fill -12 195 -12 12 215 16 minecraft:air');
  await command(client, 'fill -12 199 -12 12 199 16 minecraft:stone');
  await command(client, 'setblock 7 199 4 minecraft:grass_block');
  for (const [x, shape] of shapes) {
    await command(client, `setblock ${x} 200 4 tfaura:${shape}`);
  }
  await command(client, 'setblock 8 200 4 tfaura:wood/potted_sapling/ancient');

  await new Promise(resolve => setTimeout(resolve, 3000));
  screenshot(client, 'AC-F001-001', 'blocks');

  await command(client, 'fill -8 200 -8 8 206 -8 minecraft:stone');
  const rows = [items.slice(0, 5), items.slice(5, 10), items.slice(10)];
  for (let row = 0; row < rows.length; row++) {
    for (let column = 0; column < rows[row].length; column++) {
      const x = (column - (rows[row].length - 1) / 2) * 2;
      const y = 201 + row;
      await command(client, `summon minecraft:item_frame ${x} ${y} -7 {Facing:3b,Fixed:1b,ItemRotation:0b,Item:{id:"tfaura:${rows[row][column]}",count:1}}`);
    }
  }

  await camera(client, { x: 0.5, y: 202.2, z: 1.5, yaw: 180, pitch: 0 });
  await new Promise(resolve => setTimeout(resolve, 3000));
  screenshot(client, 'AC-F001-001', 'items');
});
