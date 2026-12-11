const { scenario, command, mct, screenshot } = await import(process.env.HARNESS_E2E_LIB);

function collectSlots(node, found = []) {
  if (Array.isArray(node)) {
    node.forEach((child) => collectSlots(child, found));
  } else if (node && typeof node === 'object') {
    if (typeof node.slot === 'number' || typeof node.index === 'number' || typeof node.slotIndex === 'number') {
      found.push(node);
    }
    Object.values(node).forEach((child) => collectSlots(child, found));
  }
  return found;
}

function slotIndex(slot) {
  return slot.slot ?? slot.index ?? slot.slotIndex;
}

function coordinates(slot) {
  const x = slot.centerX ?? slot.screenX ?? slot.x ?? slot.slotX ?? slot.center?.x;
  const y = slot.centerY ?? slot.screenY ?? slot.y ?? slot.slotY ?? slot.center?.y;
  return { x, y };
}

function itemId(slot) {
  const item = slot.item ?? slot.stack ?? {};
  return String(item.type ?? item.id ?? item.item ?? item.itemId ?? item.name ?? '');
}

function snapshotSlots(payload) {
  const data = payload?.data ?? payload;
  const slots = data?.data?.slots ?? data?.slots;
  if (Array.isArray(slots)) {
    return slots;
  }
  return collectSlots(data).filter((slot) => slot.item || slot.stack);
}

async function findSlots(client) {
  for (let attempt = 0; attempt < 10; attempt++) {
    const snapshot = await mct(client, 'gui', 'snapshot');
    const slots = snapshotSlots(snapshot);
    const disabled = slots.find((slot) => itemId(slot).includes('oak_generator'));
    const outOfScope = slots.find((slot) => itemId(slot).includes('sky_pickaxe'));
    if (disabled && outOfScope) {
      const layout = collectSlots(await mct(client, 'gui', 'layout'));
      const disabledSlot = layout.find((slot) => slotIndex(slot) === slotIndex(disabled));
      const outOfScopeSlot = layout.find((slot) => slotIndex(slot) === slotIndex(outOfScope));
      if (disabledSlot && outOfScopeSlot) {
        return { disabled: disabledSlot, outOfScope: outOfScopeSlot };
      }
    }
    await mct(client, 'wait', '--ticks', 5);
  }
  throw new Error('Inventory slots for naturesaura:oak_generator and naturesaura:sky_pickaxe were not found');
}

await scenario(async ({ clients }) => {
  const client = clients[0];

  await command(client, 'gamemode creative @s');
  await command(client, 'clear @s');
  await command(client, 'give @s naturesaura:oak_generator');
  await command(client, 'give @s naturesaura:sky_pickaxe');
  await mct(client, 'wait', '--ticks', 5);

  await mct(client, 'input', 'key', 'press', 'e');
  await mct(client, 'gui', 'wait-open', '--timeout', '15');

  const { disabled, outOfScope } = await findSlots(client);
  const disabledPosition = coordinates(disabled);
  const outOfScopePosition = coordinates(outOfScope);
  if (!Number.isFinite(disabledPosition.x) || !Number.isFinite(disabledPosition.y)
    || !Number.isFinite(outOfScopePosition.x) || !Number.isFinite(outOfScopePosition.y)) {
    throw new Error('GUI layout did not return slot screen coordinates');
  }

  await mct(client, 'input', 'mouse-move', String(disabledPosition.x), String(disabledPosition.y));
  await mct(client, 'wait', '--ticks', 5);
  screenshot(client, 'AC-F016-003', 'disabled-device-tooltip');

  await mct(client, 'input', 'mouse-move', String(outOfScopePosition.x), String(outOfScopePosition.y));
  await mct(client, 'wait', '--ticks', 5);
  screenshot(client, 'AC-F016-003', 'out-of-scope-tooltip');
});
