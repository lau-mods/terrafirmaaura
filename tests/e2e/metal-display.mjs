const { scenario, command, camera, screenshot } = await import(process.env.HARNESS_E2E_LIB);

const forms = ['ingot', 'double_ingot', 'sheet', 'double_sheet', 'rod'];
const metals = ['infused_iron', 'tainted_gold', 'sky', 'depth'];

await scenario(async ({ clients }) => {
  const client = clients[0];

  command(client, 'fill -10 99 -10 10 99 10 minecraft:stone');
  command(client, 'fill -6 100 -8 6 106 -8 minecraft:stone');

  for (let row = 0; row < metals.length; row++) {
    for (let column = 0; column < forms.length; column++) {
      const x = -4 + column * 2;
      const y = 101 + row;
      const item = `tfaura:metal/${forms[column]}/${metals[row]}`;
      command(client, `summon minecraft:item_frame ${x} ${y} -7 {Facing:3b,Fixed:1b,ItemRotation:0b,Item:{id:"${item}",count:1}}`);
    }
  }

  await camera(client, { x: 0.5, y: 102.2, z: 1.5, yaw: 180, pitch: 8 });
  screenshot(client, 'AC-F005-002', 'items');

  const pileX = [-6, -2, 2, 6];
  for (let i = 0; i < metals.length; i++) {
    const x = pileX[i];
    const stack = `{id:"tfaura:metal/ingot/${metals[i]}",count:1}`;
    command(client, `setblock ${x} 100 -4 tfc:ingot_pile[count=8]`);
    command(client, `data merge block ${x} 100 -4 {stacks:[${Array(8).fill(stack).join(',')}]}`);
  }
  await new Promise(resolve => setTimeout(resolve, 1000));
  command(client, 'tp @s 5000 200 5000');
  command(client, 'tp @s 0.5 101.6 1.0');
  await new Promise(resolve => setTimeout(resolve, 1000));

  await camera(client, { x: 0.5, y: 101.6, z: 1.0, yaw: 180, pitch: 20 });
  screenshot(client, 'AC-F005-002', 'ingot-piles');

  for (let i = 0; i < metals.length; i++) {
    const x = pileX[i];
    for (let dx = -1; dx <= 1; dx++) {
      for (let dz = -1; dz <= 1; dz++) {
        command(client, `setblock ${x + dx} 99 ${2 + dz} tfc:fluid/metal/${metals[i]}`);
      }
    }
  }
  await new Promise(resolve => setTimeout(resolve, 1000));

  await camera(client, { x: 0.5, y: 103, z: 8.5, yaw: 180, pitch: 35 });
  screenshot(client, 'AC-F005-002', 'molten-metals');
});
