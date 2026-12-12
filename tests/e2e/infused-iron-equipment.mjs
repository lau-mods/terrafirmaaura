const { scenario, command, camera, screenshot } = await import(process.env.HARNESS_E2E_LIB);

const parts = [
  'pickaxe_head',
  'axe_head',
  'shovel_head',
  'hoe_head',
  'sword_blade',
  'unfinished_helmet',
  'unfinished_chestplate',
  'unfinished_greaves',
  'unfinished_boots'
];

const equipment = [
  'infused_iron_pickaxe',
  'infused_iron_axe',
  'infused_iron_shovel',
  'infused_iron_hoe',
  'infused_iron_sword',
  'infused_iron_helmet',
  'infused_iron_chest',
  'infused_iron_pants',
  'infused_iron_shoes'
];

function frame(client, item, x, y) {
  command(client, `summon minecraft:item_frame ${x} ${y} -7 {Facing:3b,Fixed:1b,ItemRotation:0b,Item:{id:"${item}",count:1}}`);
}

await scenario(async ({ clients }) => {
  const client = clients[0];

  command(client, 'fill -10 99 -10 10 99 10 minecraft:stone');
  command(client, 'fill -6 100 -8 6 107 -8 minecraft:stone');

  for (let i = 0; i < parts.length; i++) {
    frame(client, `tfaura:metal/${parts[i]}/infused_iron`, -4 + i, 102);
  }
  for (let i = 0; i < equipment.length; i++) {
    frame(client, `naturesaura:${equipment[i]}`, -4 + i, 104);
  }

  await camera(client, { x: 0.5, y: 103.2, z: 2.5, yaw: 180, pitch: 8 });
  screenshot(client, 'AC-F008-003', 'intermediates-and-equipment');

  command(client, 'summon minecraft:armor_stand 0.5 100 -1.5 {Rotation:[180f,0f],ShowArms:1b,NoBasePlate:1b}');
  command(client, 'item replace entity @e[type=minecraft:armor_stand,limit=1] armor.head with naturesaura:infused_iron_helmet');
  command(client, 'item replace entity @e[type=minecraft:armor_stand,limit=1] armor.chest with naturesaura:infused_iron_chest');
  command(client, 'item replace entity @e[type=minecraft:armor_stand,limit=1] armor.legs with naturesaura:infused_iron_pants');
  command(client, 'item replace entity @e[type=minecraft:armor_stand,limit=1] armor.feet with naturesaura:infused_iron_shoes');
  await camera(client, { x: 0.5, y: 101.2, z: 2.5, yaw: 180, pitch: 4 });
  screenshot(client, 'AC-F008-003', 'equipped-armor');
});
