---
title: Jobs
sidebar_position: 10
---

# Jobs

Some work is not "deliver these items": dig out a cellar under your house, clear a quarry, empty a hill, or anything
you can describe in words. Post it as a **job** and a company does it for you. For work in an area, the company gets
access to just that area while it works, and is paid when the work checks out. For a **contract**, you decide whether
the work is done.

The **Jobs** page of the [dashboard](./dashboard.md#jobs) lists your jobs, the jobs your company works on and the open
ones. **Post a job** there asks first what kind of work it is: a contract opens its form, dig, terraform, harvest and
build open your stored areas with that kind already chosen. Open a job to take every step you may take: describe,
approve, reject, dispute, give more time, cancel. An area needs a selection in the world, so it is stored in game first;
dig, terraform and build jobs are finished in game too, where their area is checked.

In game, `/order job` and `/company job` open the same kind of menu: a list of jobs, each opening the job with buttons
for what you may do now, as a chat menu or as a dialog where the server shows dialogs. Steps that change a job for
good ask before they run, and steps that need a reason or hours take it in the menu.

While you stand in the area of a dig, terraform or build job your company works on, a bar at the top of the screen
shows how far the work is; it goes when you leave the area. The dashboard shows the last check of a job's area too
when you are on the server of its area.

## Areas

Dig, terraform and harvest jobs need an area. Mark its two opposite corners without any other plugin:

- `/order job area corner 1` and `/order job area corner 2` mark a corner at the block you stand in, or
- `/order job area tool` gives you the area tool, a feather: left-click a block for corner 1, right-click one for
  corner 2.

The job commands use the area you marked, or else your WorldEdit selection. Store an area to use it again, here or on
the dashboard: `/order job area save <name>` stores the marked area (or your WorldEdit selection), and
`/order job area plot <name>` stores the plot you stand on and own. `/order job area` lists your areas,
`/order job area use <name>` marks one again for the next job, `/order job area show <name>` outlines it, and
`/order job area delete <name>` removes it. Names are up to 32 letters, digits, dashes or underscores; the server sets
how many you may keep (10 by default). An area belongs to the server it was stored on: in game you use it there, and
the dashboard posts its jobs there.

## Posting a job

A job lies on your land: wholly on one plot or claim you own (PlotSquared, GriefPrevention, HuskClaims, Lands or
Towny, whichever the server uses), wholly in one region you own (WorldGuard), or on land of nobody in worlds where the
server allows it. The area must stay inside one plot or claim: on Towny a single plot unless the whole plot group is
yours, on Lands a sub area counts on its own. Any other land, a road, or the area of another job that waits or is
worked on refuses it, and so does an area that reaches above or below the world or touches too many chunks. You may
have a few jobs waiting at once.

- **Mark an area**, then post it: `/order job dig <price> <hours> <title>`. See [Areas](#areas) for marking one;
  a WorldEdit selection (`//pos1`, `//pos2`) works too.
- **Post it on a stored area on the dashboard:** on the Jobs page, press **Post a job**, pick dig, terraform, harvest
  or build, then the area, even while you are not online. **Your areas** further down does the same, with the kind
  chosen in the form.
- **Or use your whole plot:** stand on the ground of your plot and post
  `/order job dig plot <price> <hours> <depth> <title>`. The area is the plot, from the block below your feet down
  `depth` blocks.

`price` is what the company gets, `hours` how long it has to finish once it takes the job. You pay the price and the
[order fee](../companies/claiming-and-delivering.md) at once; the server holds the money until the job is done.

A **dig job** is done when every block of the area is air, water or lava. Blocks nobody can break, such as bedrock,
count as cleared. The company keeps what it digs, unless you choose otherwise ([Dug blocks and fill](#dug-blocks-and-fill)).

A **terraform job** levels the area: every column must be solid up to a height you choose and empty above it. Mark the
area so it reaches from the lowest block that must be filled to the highest that must go, then post `/order job
terraform <price> <hours> <y> <title>`, where `y` is the height of the top solid layer. With `/order job terraform
surface <block> <price> <hours> <y> <title>` the top layer must also be made of one block, such as `grass_block` (type
the name without `minecraft:`; the command suggests the blocks it takes). Blocks players can not place and keep in
survival, such as bedrock, spawners or farmland, are refused, and so are blocks that change by themselves, such as
copper that is not waxed or concrete powder. Above `y` the area must be air, water or lava; at or below it any solid
block counts. Blocks nobody can break count as done. The company brings the blocks it fills with and keeps what it digs,
unless you choose otherwise ([Dug blocks and fill](#dug-blocks-and-fill)).

To level your whole plot, stand on it and post `/order job terraform plot <price> <hours> <y> <title>` (or `terraform
plot surface <block> ...`). The area is your plot from its lowest ground (or `y`, when that is lower) up to its highest
block, so `y` may lie below the ground: everything above it is dug out, and every column is made solid up to `y`. The
plot's own bounds limit how deep it can go, and your land plugin must let the company build that deep.

### Dug blocks and fill

When you post a dig, terraform or build job under **Your areas** on the dashboard, two choices decide where the
materials go and come from, where the server allows them (`dugToStock` and `suppliedFill` in
[jobs.yml](../admin/configuration/jobs-yml.md)):

- **The blocks the company digs go into my stock:** what the company digs out as the job asks goes into the job's stock
  instead of to the company, as plain items; items with contents of their own, such as a filled shulker box, still drop.
  Blocks the company placed there itself stay its own. The stock comes back to your item returns (`/order returns`)
  when the job ends; a job given back or overdue keeps it for the next company.
- **I supply the fill (terraform):** you name a fill block, `dirt` by default. The job is saved as a
  [draft](#drafts) whose stock takes the blocks to fill the area as it stands now: the surface block for the top layer
  when you named one, the fill block below it. Hand them in as for a supplied build job and post the draft once nothing
  is missing; the company fills the area with magic blocks from the job chest, as for a supplied build job, and
`/company job ghosts <id>` shows the fill still missing. Only magic blocks and `buildWhitelist` go where the fill goes;
elsewhere the company works as on any terraform job.

For dig and terraform jobs the form shows how many blocks would be dug out and filled in and what they are worth. When
what the company has to bring, less what it keeps, is worth more than the price, it asks for a tick, as companies may
pass such a job by. Jobs posted in game keep the default: the company keeps what it digs and brings its fill. The job's
page and `/order job info <id>` say which choices a job has. A draft keeps its choices even when the server turns one off
later.

When your land changes hands while a job waits or is worked on, for example a plot you sold, the job is cancelled. A
waiting job gives its price back to you. A job a company works on pays the company for the share of the area it cleared,
and the rest of the price comes back to you. Blocks of a dig area that were already clear when you posted it do not
count as cleared. You and the company are told the share done and how many blocks were left. The fee is kept either way.
While a company works on your job, only its members may place blocks or pour buckets in the area.

## Build jobs

A **build job** asks a company to build a schematic. The server's schematics are listed by `/order job schematics`; an
admin puts them into the plugin's `schematics` folder. Where the server allows it, you can also upload your own
schematics under **Your schematics** on the dashboard's Jobs page: each upload is cleaned of the contents of containers,
command blocks and creatures, and the dashboard says what was removed. A file may be at most 512 KB, its box must fit
the server's size for build jobs, and the server sets how many you may keep. Your uploads are listed with `/order job
schematics` and used by their name like the server's; one of yours comes first when both have the same name. Stand where
the schematic's origin should be and preview it with `/order job blueprint <schematic> <rotation>`, where `rotation`
turns it clockwise by 0, 90, 180 or 270 degrees: its outline and small glowing copies of its blocks show where it would
stand for 30 seconds, only for you, and the chat says what its blocks cost at the server's prices. A preview can be
shown every 10 seconds; a large schematic shows its lowest 4096 blocks.

When it fits, post it from the same spot: `/order job build <schematic> <rotation> <price> <hours> <title>` previews
it once more and asks you to confirm with the button or `/order job build confirm`. If the price is below what the
blocks cost, the question says so, as companies may pass such a job by; you can still post it. The area is the box the
schematic covers there, and it must lie on your land like any other job. The cost of its blocks is shown on the job in
game and on the dashboard too.

On the dashboard, **Your areas** on the Jobs page posts a build job on a stored area without going there: choose one of
the server's schematics or your own, turn it, and place it on the map of the area, which shows the top block of each
column from above. It must lie inside the area, and it stands on the ground of its origin's column as if you stood there
in game. A price below what its blocks cost needs a tick to confirm. Areas of up to 128 by 128 columns are drawn.

### Supplied materials

You can also hand the materials of a build job over yourself: `/order job build supplied` at the confirm step, or the
tick *I supply the materials* under **Your areas**. Such a job is saved as a [draft](#drafts) and its materials go into
its stock. `/order job draft <id>` opens a chest whose top rows show what the stock still lacks; put the items into
the rows below and close it. What is needed goes into the stock, everything else comes back, and full buckets come
back empty. `/order job draft take <id>`, or **Take from inventory** in the draft's menu, takes what the stock still
lacks straight out of your inventory and hotbar, plain items only. On the dashboard, **Take from my inventory** does
the same while you are online on a server, and **Take from item returns** fills the stock from your item returns
(`/order returns`). What a draft's stock holds comes back only when the job ends or the draft is deleted. Blocks
nobody can place by hand, such as spawners, are left out of the schematic; the preview lists them. The job can be posted once nothing is
missing, and no warning about the cost of its blocks is shown. When the job ends, however it ends, what is left of its
stock goes to your item returns; a job given back or overdue keeps its stock for the next company.

The company working a supplied job builds it from the stock only. A member gets the job chest with `/company job chest
<id>` and places it in the job's area where the schematic asks for nothing. Using it lists every item the schematic
takes with what the stock still holds; a click gives a **magic block** of that type. Using a magic block on a block
puts exactly the block the schematic asks for where it would be placed, turned and connected as it has it, and takes the
item from the stock; the magic block stays in the hand. A door, bed or tall plant is placed whole from its lower or
first half for one item. Magic water pours a source wherever the schematic has one once the stock holds two water
buckets; magic lava takes a lava bucket per source, and nobody of the company can fill a bucket there. Besides magic
blocks only the blocks of `buildWhitelist` (scaffolding by default) may be placed in the area. Magic blocks are worth
nothing anywhere else and can not be dropped or stored; they go when their holder dies, quits, leaves the company,
walks more than 8 blocks away from the area, or the job is no longer worked on. The job chest goes with the job.

A company that owns the [builder's tool perk](../companies/perks.md) gets its tool with `/company job tool`. Used on
a block in the area, it places whatever the schematic asks for there, from the stock, as the magic block of that type
would, and pours the water and lava sources of the schematic; no picking at the job chest. The tool is worth nothing
anywhere else, and it stops working while the company can not use the perk. It can not be stored; dropping it removes
it, and so does death, as `/company job tool` gives it again.

A member who breaks a block the schematic asks for, or one placed from the stock, gets no drop and no experience: the
item goes back into the stock and the spot is open again. When anyone else breaks a block placed from the stock, you as
the owner included, the spot still counts as placed for the job and for the member's work, and the block drops for
whoever broke it. A block placed from the stock that pops off or is washed away goes back into the stock; explosions,
pistons and gravity leave such blocks where they are.

The job is done when enough of the schematic's blocks are in place and its spots to dig are clear: `buildMatchPercent`
(95 % by default) in [jobs.yml](../admin/configuration/jobs-yml.md). A block counts when its type is right and it is
turned as the schematic has it: which way it faces, its top or bottom half, its axis, a door's hinge, a slab's half. How
a fence or wall connects and the corner shape of a stair are left to the neighbours and never count. Where the schematic
has air, anything goes, so terrain and furniture never hold the job up. A schematic may reach into the ground, such as a
house with a cellar: where the schematic has air or water and solid ground lies there when you post it, below the
surface of its column, that block must be dug out; plants, snow and leaves stay. The preview marks those spots red and
says how many there are; digging them counts as work, and the company keeps what it digs.

While the company builds, its members may place only the block the schematic asks for at a spot, plus the blocks of
`buildWhitelist` (scaffolding by default) anywhere to build up; anything else is refused with what the spot asks for.
A block of the right type placed turned another way is turned as the schematic has it. Blocks of two parts, such as
doors and beds, joined chests and slabs that are or should be double are not turned and must be placed the right way.

Members of the company see what is missing with `/company job ghosts <id>`: small glowing copies of the missing and
wrong blocks around them, within `buildGhostRadius` blocks (8 by default), nearest first and only for them. The ghosts
follow you as you move and go when you leave the job's world. `/company job ghosts highlight <id>` makes every missing
and wrong block of the job glow for 30 seconds instead, the nearest 2048 first, so gaps are found; afterwards the ghosts
around you come back. It can be used every 10 seconds. `/company job ghosts off` hides them. A ghost goes away as its
block is placed the right way and comes back when the block is broken; they all go when the job is no longer worked
on. Placing a block the schematic asks for counts as work, once for each spot, and so does taking out a wrong block.

## Harvest jobs

A **harvest job** keeps a field harvested for a time. Mark the field and post `/order job harvest <price per item>
<budget> <hours> <title>`, or stand on your plot and post `/order job harvest plot <price per item> <budget> <hours>
<height> <title>`, where the field is your plot from the block below your feet up `height` layers. You pay the budget
and the fee at once. Once a company takes the job it harvests for `hours`, and each item it harvests is paid from the
budget at the price per item, taxed and with the treasury cut like an order payout.

While the company works on it, its members can only harvest in the field:

- Wheat, carrots, potatoes, beetroots, nether wart and cocoa only when ripe. The crop is replanted at once; one seed of
  the yield is kept back for that.
- Sugar cane, bamboo, cactus and kelp only above the lowest block, which stays to grow again.
- Melons and pumpkins only the fruit, never the stem.
- Sweet berries and glow berries are picked by using a ripe bush or a vine with berries; the plant stays.
- Nothing else in the field can be broken, and neither players nor mobs trample the farmland. Members may plant field
  crops but not place other blocks or pour buckets there, and what they placed is no harvest.

Nothing drops: the harvest goes into the job's **stock**. List it with `/order job stock <id>` and take it with
`/order job collect <id>`, or collect it on the dashboard into your item returns (`/order returns`); what does not fit
into your inventory stays in the stock. The stock waits for you after the
job ended.

The job ends when its time or budget runs out, when the company ends it, or when you end it with `/order job end <id>`.
The rest of the budget comes back to you, the fee is kept, and the company keeps what it was paid. Running out of time
costs a harvest company nothing. A harvest job has no approval and no disputes.

## Contracts

A **contract** is work described in words, such as "build me a stable" or "bring 64 lanterns to my shop". On the
dashboard, **Post a contract** on the Jobs page takes a title, a description, the price and the hours, and may place it
at one of your stored areas or where you were last in game; every company then sees that place. In game, stand where the
work is and post `/order job contract <price> <hours> <title>`, then describe it with `/order job describe <id> <text>`
while nobody has taken it yet. A contract gives the company no access to your land; agree on that with them in game.

There is no check. When the company says the work is done, your inbox asks you to approve or reject it:

- **Approve and pay** on the job's page (`/order job approve <id>` in game): the company is paid.
- **Reject** with a reason (`/order job reject <id> <reason>`): the company is back at work. The time it waited for your
  answer is added to its time, so your delay costs it nothing.
- **No answer:** after `approveHours` (72 by default, in [jobs.yml](../admin/configuration/jobs-yml.md)) the contract is
  approved and paid.

You may also approve a dig job early, before every block is gone, when the rest does not matter to you. It is paid as
it stands.

The job's page keeps the whole review: each time the company said the work is done and each time you sent it back,
with your reason. Some servers let you approve dig, terraform and build jobs too (`approveAreaJobs` in
[jobs.yml](../admin/configuration/jobs-yml.md)): once the check of the area passes, the job waits for you like a
contract instead of being paid at once.

## Cancelling a taken job

A job nobody has taken yet you cancel at once. Once a company works on it, **Ask to cancel** on the job's page (or
`/order job cancel <id>`) asks the company to let it go. When the company agrees (**Let it be cancelled**, or
`/company job cancel accept <id>`), the job is cancelled as if nobody had taken it: the price comes back to you, the fee
is kept, and the company is not penalized. When it refuses (`/company job cancel refuse <id>`), it keeps working and you
may ask again. A request stays open until the company answers or the job leaves its hands, so ask only when you mean
it. A harvest job is not asked about: end it yourself with `/order job end <id>`.

## Disputes

When you and the company can not agree, either side opens a **dispute** about a job a company works on or that waits for
your answer: **Dispute** on the job's page, or `/order job dispute <id> <reason>` (`/company job dispute <id> <reason>`
for the company). The job is frozen: the company's access ends, its time stops, and nobody, you included, may place
blocks or pour into its area. A dispute the owner opens frees the company's order slot meanwhile; one the company opens
keeps it. An admin looks at it and decides how the price is split: anything from all of it to the company to all of it
back to you. The fee is kept.

Until then, the side that opened the dispute may withdraw it (**Withdraw dispute**, `/order job withdraw <id>` or
`/company job withdraw <id>`): the job goes back to where it was, and the company gets the time the dispute lasted
added. Work the company had already said is done waits for your answer again, with the time to approve it running on as
before. You may also still approve the job, which pays the company in full and ends the dispute.

## More time

A job can turn out to need more time than you gave it, such as levelling a large area. While a company works on your
job, you may give it more hours: **Give more time** on the job's page, or `/order job extend <id> <hours>`. It costs
nothing; the price stays as posted.

The company may also ask (**Ask for more time**, or `/company job extend <id> <hours> <reason>`). You get a notice, and
the job's page shows **Grant more time** and **Refuse more time** (`/order job extension grant <id>`,
`/order job extension refuse <id> [reason]` in game); the request also shows in `/order job info`. The company's time
keeps running while you decide, and a company may ask only a few times per job (3 by default).

More time is given only while the company works on the job and its time has not run out: not while the job waits for
your approval or is disputed. Giving more time yourself also answers an open request. A request is dropped without
notice once the job is done, disputed or given back; when the server switches extensions off, open requests can only
be refused.

A job may have at most `maxTotalHours` in all (336 by default), counted from when the company took it; the time added
back after a rejection or a dispute does not count. When the job is given back or its time runs out, the next company
starts with the job's original hours. For a harvest job, more time means harvesting longer from the same budget.

## Your jobs

Your jobs are under *Your jobs* on the dashboard's Jobs page, with everything you can do with each. These commands are
for what happens only in game:

| Command | What it does |
|---|---|
| `/order job schematics` | Lists the schematics build jobs may use. |
| `/order job blueprint <schematic> <rotation>` | Previews a schematic placed where you stand and tells what its blocks cost. |
| `/order job build <schematic> <rotation> <price> <hours> <title>` | Previews a build job of a schematic placed where you stand and asks to confirm it. |
| `/order job build confirm` | Posts the build job you were asked to confirm. |
| `/order job build draft` | Saves the build job you were asked to confirm as a draft instead. |
| `/order job build supplied` | Saves the build job you were asked to confirm as a draft whose materials you supply. |
| `/order job post <id>` | Posts one of your drafts, on the server of its area. |
| `/order job draft <id>` | Opens the chest to hand in the materials of a supplied draft. |
| `/order job draft take <id>` | Takes what a supplied draft still lacks out of your inventory. |
| `/order job draft delete <id>` | Deletes one of your drafts. |
| `/order job terraform plot [surface <block>] <price> <hours> <y> <title>` | Posts a terraform job on your whole plot, dug out down to `y` when that lies below the ground. |
| `/order job harvest <price per item> <budget> <hours> <title>` | Posts a harvest job on the field you marked. |
| `/order job harvest plot <price per item> <budget> <hours> <height> <title>` | Posts a harvest job on your whole plot. |
| `/order job stock <id>` | Lists the stock of one of your jobs: what a harvest job harvested, the materials you supply, or the blocks dug for you. |
| `/order job collect <id>` | Takes the stock of a harvest job into your inventory. |
| `/order job area corner <1\|2>`, `/order job area tool` | Marks a corner of an area, at your feet or with the area tool. |
| `/order job area save <name>`, `/order job area plot <name>` | Stores the marked area or your plot. |
| `/order job area`, `use`, `show`, `delete <name>` | Lists, marks again, outlines or deletes your stored areas. |

`/order job` and `/order job info <id>` show your jobs in game; the [Commands](../reference/commands.md) page lists
every job command.

### Drafts

A job you are not ready to post can be saved as a **draft**: on the dashboard with **Save as draft** under any posting
form, in game with `/order job build draft` at the confirm step of a build job. A draft is listed under your jobs, but
companies do not see it, nothing is charged and its land is not checked or held. Change its title, price and time on the
dashboard, post it with **Post** or `/order job post <id>`, or delete it. Posting checks everything a new job is checked
for, its land where it lies now included, and charges price and fee then. Deleting a draft sends what its stock holds to
your item returns. You keep at most `maxDrafts` drafts, 2 by default, and a draft waits `draftDays` (14 by default)
after it was saved, whatever you edit ([jobs.yml](../admin/configuration/jobs-yml.md)): your inbox tells you a day before,
then the draft is deleted and its stock goes to your item returns. The draft's page and `/order job info <id>` show
when.

A job waits for a company for some days (`openDays` in [jobs.yml](../admin/configuration/jobs-yml.md)). When nobody
takes it, it expires and price and fee come back. The plugin never tells you which company works on your job; your inbox
tells you when it is taken, given back, done, waiting for your answer, disputed, settled or expired. The land plugins
may still show who has access, for example in the members of the job's WorldGuard region.

## Working on jobs

Members with the *manage orders* permission run the company's jobs. On the dashboard's Jobs page they **Take** an
open job (it uses one of your company's order slots), **Give back** one, say a contract is done, end a harvest,
**Dispute**, **Withdraw dispute** and **Ask for more time**. Some steps happen in game, on the server of the job's
area:

| Command | What it does |
|---|---|
| `/company job done <id>` | Checks the area of a dig, terraform or build job and, when the work is done, pays the job. |
| `/company job ghosts <id>` | Shows the missing and wrong blocks of a build job around you, following you. Add `highlight` before the id to make all of them glow for a while; `/company job ghosts off` hides them. |
| `/company job chest <id>` | Gives you the job chest of a supplied build or terraform job, to pick its magic blocks. |
| `/company job tool` | Gives you your company's builder's tool, when it owns that perk. |

`/company job` lists the open jobs in game, and the [Commands](../reference/commands.md) page has the rest.

While your company has the job, its members may change the area: on a plot they are trusted, in a region a job region
lists them as members. Members who only have access through the job can not break or place blocks, use buckets, open
chests, press buttons or levers, or hit entities on the plot outside the areas of their jobs; they can still open doors,
gates and trapdoors and fight monsters. Nobody but staff may pour lava, place TNT or set fire in the area while a
company works on it. The access ends within half a minute when the job is done, given back, or its time runs out; then
the job is open again for every company. Giving a job back or running out of time costs your company level progress,
like an order. When your company is disbanded, its jobs are open again.

When the job is done, the price is split among the members by the blocks each of them broke in the area. Blocks placed
during the job do not count when they are broken again; a block left in the area keeps the job from being done. In a
terraform job, breaking counts only above the target height and for top layer blocks that are not the surface block,
and placing a block counts when it fills its spot as the target asks, once for each spot. Putting back a block you
took out below the target earns nothing. Each
part is taxed and shares the [treasury cut](../companies/treasury.md) like an order payout; the tax and fee reductions
of [server events](./server-events.md) apply. Members who left the company keep the part they earned. When nobody's
work was counted, the member who finished it gets it all.
