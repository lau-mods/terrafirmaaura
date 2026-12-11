const { scenario, command, camera, screenshot, mct } = await import(process.env.HARNESS_E2E_LIB);

function unwrap(payload) {
  const data = payload?.data ?? payload;
  return data?.data ?? data;
}

function slotsOf(payload) {
  const data = unwrap(payload);
  return data?.slots ?? [];
}

function itemId(slot) {
  const item = slot.item ?? slot.stack ?? {};
  return String(item.type ?? item.id ?? item.item ?? item.itemId ?? item.name ?? '');
}

function slotCenter(slot) {
  return {
    x: slot.centerX ?? slot.screenX ?? slot.x ?? slot.slotX ?? slot.center?.x,
    y: slot.centerY ?? slot.screenY ?? slot.y ?? slot.slotY ?? slot.center?.y,
  };
}

await scenario(async ({ clients }) => {
  const client = clients[0];

  await command(client, 'gamemode creative @s');
  await command(client, 'gamerule doDaylightCycle false');
  await command(client, 'gamerule doWeatherCycle false');
  await command(client, 'time set day');
  await command(client, 'weather clear');
  await mct(client, 'wait', '--ticks', 5);

  await mct(client, 'input', 'key', 'press', 'e');
  await mct(client, 'gui', 'wait-open', '--timeout', '15');

  const layout = unwrap(await mct(client, 'gui', 'layout'));
  const left = Math.floor((layout.scaledWidth - 195) / 2);
  const top = Math.floor((layout.scaledHeight - 136) / 2);
  let lumber = null;

  const tabs = [];
  for (let column = 0; column < 7; column++) {
    tabs.push({ x: left + column * 27 + 13, y: top - 32 + 16 });
  }
  for (let column = 0; column < 3; column++) {
    tabs.push({ x: left + column * 27 + 13, y: top + 136 + 16 });
  }

  for (const tab of tabs) {
    await mct(client, 'input', 'click', String(tab.x), String(tab.y));
    await mct(client, 'wait', '--ticks', 2);
    const slots = slotsOf(await mct(client, 'gui', 'snapshot'));
    lumber = slots.find((slot) => itemId(slot).includes('tfaura:wood/lumber/ancient'));
    if (lumber) {
      break;
    }
  }

  if (!lumber) {
    throw new Error('The TFAura creative tab did not expose Ancient Lumber');
  }

  const slotIndex = lumber.slot ?? lumber.index ?? lumber.slotIndex;
  const positions = unwrap(await mct(client, 'gui', 'layout')).slots ?? [];
  const lumberPosition = positions.find((slot) => (slot.slot ?? slot.index ?? slot.slotIndex) === slotIndex);
  const center = slotCenter(lumberPosition ?? lumber);
  if (!Number.isFinite(center.x) || !Number.isFinite(center.y)) {
    throw new Error('GUI layout did not return the Ancient Lumber slot coordinates');
  }
  await mct(client, 'input', 'mouse-move', String(center.x), String(center.y));
  await mct(client, 'wait', '--ticks', 5);
  screenshot(client, 'AC-F017-002', 'creative-tab-tooltip');

  await mct(client, 'gui', 'close');
  await command(client, 'gamemode spectator @s');
  await camera(client, { x: 0.5, y: 103.2, z: 5.5, yaw: 180, pitch: 6 });
  await command(client, 'fill -10 98 -10 10 113 8 minecraft:air');
  await command(client, 'fill -10 99 -10 10 99 8 minecraft:stone');
  await command(client, 'fill -8 100 -8 8 112 -8 minecraft:stone');

  await command(client, 'setblock -6 100 -2 tfaura:wood/log/ancient');
  await command(client, 'setblock -4 100 -2 tfaura:wood/planks/ancient');
  await command(client, 'setblock -2 100 -2 tfaura:wood/leaves/ancient');
  await command(client, 'setblock 0 100 -2 tfaura:wood/slab/ancient[type=bottom]');
  await command(client, 'setblock 2 99 -2 minecraft:dirt');
  await command(client, 'setblock 2 100 -2 tfaura:wood/sapling/ancient');
  await command(client, 'setblock 4 99 -2 minecraft:dirt');
  await command(client, 'setblock 4 100 -2 tfaura:plant/aura_bloom');

  const showcase = [
    'tfaura:plant/aura_bloom', 'tfaura:plant/aura_cactus', 'tfaura:plant/aura_mushroom',
    'tfaura:plant/crimson_aura_mushroom', 'tfaura:plant/warped_aura_mushroom', 'tfaura:wood/sapling/ancient',
    'tfaura:wood/lumber/ancient', 'tfaura:wood/log/ancient', 'tfaura:wood/planks/ancient',
    'tfaura:wood/leaves/ancient', 'tfaura:wood/slab/ancient', 'tfaura:metal/ingot/infused_iron',
    'tfaura:metal/double_ingot/infused_iron', 'tfaura:metal/sheet/infused_iron',
    'tfaura:metal/double_sheet/infused_iron', 'tfaura:metal/rod/infused_iron',
    'tfaura:metal/ingot/tainted_gold', 'naturesaura:infused_iron_pickaxe',
    'naturesaura:infused_iron_sword', 'naturesaura:infused_iron_helmet',
    'naturesaura:infused_iron_chest', 'naturesaura:infused_iron_pants',
    'naturesaura:infused_iron_shoes', 'naturesaura:nature_altar'
  ];

  for (let i = 0; i < showcase.length; i++) {
    const x = -5 + (i % 6) * 2;
    const y = 103 + Math.floor(i / 6) * 2;
    await command(client,
      `summon minecraft:item_frame ${x} ${y} -7 {Facing:3b,Fixed:1b,ItemRotation:0b,Item:{id:"${showcase[i]}",count:1}}`);
  }

  await new Promise(resolve => setTimeout(resolve, 3000));
  await camera(client, { x: 0.5, y: 104.2, z: 1.5, yaw: 180, pitch: 6 });
  screenshot(client, 'AC-F017-003', 'content-display');
});
