const { scenario, command, camera, screenshot } = await import(process.env.HARNESS_E2E_LIB);

const plants = [
  ['aura_bloom', 'minecraft:dirt'],
  ['aura_cactus', 'minecraft:sand'],
  ['aura_mushroom', 'minecraft:dirt'],
  ['crimson_aura_mushroom', 'minecraft:crimson_nylium'],
  ['warped_aura_mushroom', 'minecraft:warped_nylium'],
];

await scenario(async ({ clients }) => {
  const client = clients[0];

  command(client, 'fill -8 98 -8 8 98 8 minecraft:stone');
  command(client, 'fill -8 99 -8 8 99 8 minecraft:dirt');
  command(client, 'fill -8 99 -2 8 103 -2 minecraft:stone');

  for (let i = 0; i < plants.length; i++) {
    const [name, soil] = plants[i];
    const x = -4 + i * 2;
    command(client, `setblock ${x} 99 0 ${soil}`);
    command(client, `setblock ${x} 100 0 tfaura:plant/${name}`);
    command(client, `summon minecraft:item_frame ${x} 102 -1 {Facing:3b,Fixed:1b,ItemRotation:0b,Item:{id:"tfaura:plant/${name}",count:1}}`);
  }

  await camera(client, { x: 0.5, y: 101.6, z: 3.5, yaw: 180, pitch: 5 });
  screenshot(client, 'AC-F003-001', 'plants-and-items');
});
