local Players = game:GetService("Players")
local TweenService = game:GetService("TweenService")
local UserInputService = game:GetService("UserInputService")

local player = Players.LocalPlayer
local playerGui = player:WaitForChild("PlayerGui")
local camera = workspace.CurrentCamera

local old = playerGui:FindFirstChild("VoidByteHub")
if old then
	old:Destroy()
end

local oldLoading = playerGui:FindFirstChild("VoidByteLoading")
if oldLoading then
	oldLoading:Destroy()
end

-- Pastas e imagens
local HubFolder = "VoidByte Hub"
local ImagesFolder = HubFolder .. "/Images"
local Assets = {}

local ImageFiles = {
	{
		Name = "Checkmark",
		File = "VoidByte Hub Checkmark Icon.png",
		Url = "https://raw.githubusercontent.com/joseericksantosgomes-a11y/Main/refs/heads/Images/VoidByte%20Hub%20Checkmark%20Icon.png"
	},
	{
		Name = "Filter",
		File = "VoidByte Hub Filter Icon.png",
		Url = "https://raw.githubusercontent.com/joseericksantosgomes-a11y/Main/refs/heads/Images/VoidByte%20Hub%20Filter%20Icon.png"
	},
	{
		Name = "Icon",
		File = "VoidByte Hub Icon.png",
		Url = "https://raw.githubusercontent.com/joseericksantosgomes-a11y/Main/refs/heads/Images/VoidByte%20Hub%20Icon.png"
	},
	{
		Name = "Search",
		File = "VoidByte Hub Magnifying glass Icon.png",
		Url = "https://raw.githubusercontent.com/joseericksantosgomes-a11y/Main/refs/heads/Images/VoidByte%20Hub%20Magnifying%20glass%20Icon.png"
	},
	{
		Name = "Maximize",
		File = "VoidByte Hub Maximize Icon.png",
		Url = "https://raw.githubusercontent.com/joseericksantosgomes-a11y/Main/refs/heads/Images/VoidByte%20Hub%20Maximize%20Icon.png"
	},
	{
		Name = "Minimize",
		File = "VoidByte Hub Minimize Icon.png",
		Url = "https://raw.githubusercontent.com/joseericksantosgomes-a11y/Main/refs/heads/Images/VoidByte%20Hub%20Minimize%20Icon.png"
	},
	{
		Name = "Close",
		File = "VoidByte Hub X Icon.png",
		Url = "https://raw.githubusercontent.com/joseericksantosgomes-a11y/Main/refs/heads/Images/VoidByte%20Hub%20X%20Icon.png"
	}
}

local Colors = {
	Background = Color3.fromRGB(7, 9, 16),
	Panel = Color3.fromRGB(11, 14, 24),
	Sidebar = Color3.fromRGB(8, 11, 19),
	Element = Color3.fromRGB(15, 20, 34),
	ElementHover = Color3.fromRGB(21, 28, 47),
	Stroke = Color3.fromRGB(123, 47, 255),
	Cyan = Color3.fromRGB(0, 245, 255),
	Blue = Color3.fromRGB(0, 102, 255),
	Purple = Color3.fromRGB(176, 38, 255),
	Text = Color3.fromRGB(240, 244, 255),
	SubText = Color3.fromRGB(138, 147, 178)
}

local function new(className, properties, parent)
	local object = Instance.new(className)
	for property, value in pairs(properties) do
		object[property] = value
	end
	if parent then
		object.Parent = parent
	end
	return object
end

local function addCorner(parent, radius)
	return new("UICorner", {
		CornerRadius = UDim.new(0, radius)
	}, parent)
end

local function addStroke(parent, color, thickness, transparency)
	return new("UIStroke", {
		Color = color,
		Thickness = thickness or 1,
		Transparency = transparency or 0,
		ApplyStrokeMode = Enum.ApplyStrokeMode.Border
	}, parent)
end

local function addGradient(parent, rotation)
	return new("UIGradient", {
		Rotation = rotation or 0,
		Color = ColorSequence.new({
			ColorSequenceKeypoint.new(0, Colors.Cyan),
			ColorSequenceKeypoint.new(0.5, Colors.Blue),
			ColorSequenceKeypoint.new(1, Colors.Purple)
		})
	}, parent)
end

local function addImage(parent, assetName, position, size, zIndex)
	local asset = Assets[assetName]
	if not asset then
		return nil
	end

	return new("ImageLabel", {
		Position = position,
		Size = size,
		BackgroundTransparency = 1,
		Image = asset,
		ScaleType = Enum.ScaleType.Fit,
		ZIndex = zIndex or 6
	}, parent)
end

-- Loading
local loadingGui = new("ScreenGui", {
	Name = "VoidByteLoading",
	ResetOnSpawn = false,
	IgnoreGuiInset = true,
	ZIndexBehavior = Enum.ZIndexBehavior.Sibling,
	DisplayOrder = 20
}, playerGui)

local loadingBackground = new("Frame", {
	Size = UDim2.new(1, 0, 1, 0),
	BackgroundColor3 = Colors.Background,
	BackgroundTransparency = 0.04,
	BorderSizePixel = 0,
	ZIndex = 1
}, loadingGui)

local loadingCard = new("CanvasGroup", {
	AnchorPoint = Vector2.new(0.5, 0.5),
	Position = UDim2.new(0.5, 0, 0.5, 0),
	Size = UDim2.new(0, 380, 0, 184),
	BackgroundColor3 = Colors.Panel,
	BorderSizePixel = 0,
	ClipsDescendants = true,
	GroupTransparency = 0,
	ZIndex = 2
}, loadingGui)
addCorner(loadingCard, 14)
addStroke(loadingCard, Colors.Stroke, 1, 0.45)

local loadingScale = new("UIScale", {
	Scale = 1
}, loadingCard)

local function updateLoadingScale()
	if not camera or not loadingCard.Parent then
		return
	end
	local viewport = camera.ViewportSize
	loadingScale.Scale = math.clamp(math.min(viewport.X / 430, viewport.Y / 250), 0.62, 1)
end

local loadingScaleConnection = nil
if camera then
	loadingScaleConnection = camera:GetPropertyChangedSignal("ViewportSize"):Connect(updateLoadingScale)
end
updateLoadingScale()

local loadingLogo = new("Frame", {
	Position = UDim2.new(0, 24, 0, 22),
	Size = UDim2.new(0, 44, 0, 44),
	BackgroundTransparency = 1,
	ZIndex = 3
}, loadingCard)

local loadingLogoText = new("TextLabel", {
	Size = UDim2.new(1, 0, 1, 0),
	BackgroundTransparency = 1,
	Font = Enum.Font.GothamBlack,
	Text = "V",
	TextColor3 = Colors.Cyan,
	TextSize = 34,
	ZIndex = 4
}, loadingLogo)

new("TextLabel", {
	Position = UDim2.new(0, 80, 0, 26),
	Size = UDim2.new(0, 240, 0, 24),
	BackgroundTransparency = 1,
	Font = Enum.Font.GothamBlack,
	Text = "VOIDBYTE HUB",
	TextColor3 = Colors.Text,
	TextSize = 19,
	TextXAlignment = Enum.TextXAlignment.Left,
	ZIndex = 3
}, loadingCard)

new("TextLabel", {
	Position = UDim2.new(0, 80, 0, 52),
	Size = UDim2.new(0, 240, 0, 16),
	BackgroundTransparency = 1,
	Font = Enum.Font.Gotham,
	Text = "Void Neon Glitch",
	TextColor3 = Colors.SubText,
	TextSize = 11,
	TextXAlignment = Enum.TextXAlignment.Left,
	ZIndex = 3
}, loadingCard)

new("TextLabel", {
	Position = UDim2.new(0, 24, 0, 88),
	Size = UDim2.new(0, 180, 0, 24),
	BackgroundTransparency = 1,
	Font = Enum.Font.GothamBold,
	Text = "Loading",
	TextColor3 = Colors.Text,
	TextSize = 18,
	TextXAlignment = Enum.TextXAlignment.Left,
	ZIndex = 3
}, loadingCard)

local loadingPercent = new("TextLabel", {
	AnchorPoint = Vector2.new(1, 0),
	Position = UDim2.new(1, -24, 0, 88),
	Size = UDim2.new(0, 70, 0, 24),
	BackgroundTransparency = 1,
	Font = Enum.Font.GothamBold,
	Text = "0%",
	TextColor3 = Colors.Cyan,
	TextSize = 16,
	TextXAlignment = Enum.TextXAlignment.Right,
	ZIndex = 3
}, loadingCard)

local loadingStatus = new("TextLabel", {
	Position = UDim2.new(0, 24, 0, 120),
	Size = UDim2.new(1, -48, 0, 18),
	BackgroundTransparency = 1,
	Font = Enum.Font.Gotham,
	Text = "Preparando...",
	TextColor3 = Colors.SubText,
	TextSize = 12,
	TextXAlignment = Enum.TextXAlignment.Left,
	TextTruncate = Enum.TextTruncate.AtEnd,
	ZIndex = 3
}, loadingCard)

local loadingTrack = new("Frame", {
	Position = UDim2.new(0, 24, 0, 150),
	Size = UDim2.new(1, -48, 0, 6),
	BackgroundColor3 = Colors.Element,
	BorderSizePixel = 0,
	ZIndex = 3
}, loadingCard)
addCorner(loadingTrack, 3)
addStroke(loadingTrack, Colors.Stroke, 1, 0.65)

local loadingFill = new("Frame", {
	Size = UDim2.new(0, 0, 1, 0),
	BackgroundColor3 = Color3.new(1, 1, 1),
	BorderSizePixel = 0,
	ZIndex = 4
}, loadingTrack)
addCorner(loadingFill, 3)
addGradient(loadingFill, 0)

local loadingTotal = 3 + (#ImageFiles * 2)
local loadingCurrent = 0

local function refreshLoadingProgress()
	local percent = math.clamp(loadingCurrent / loadingTotal, 0, 1)
	loadingPercent.Text = tostring(math.floor(percent * 100 + 0.5)) .. "%"

	TweenService:Create(loadingFill, TweenInfo.new(0.25, Enum.EasingStyle.Quad, Enum.EasingDirection.Out), {
		Size = UDim2.new(percent, 0, 1, 0)
	}):Play()
end

local function setLoadingStatus(text)
	loadingStatus.Text = text
	task.wait(0.04)
end

local function completeLoadingStep()
	loadingCurrent = math.min(loadingCurrent + 1, loadingTotal)
	refreshLoadingProgress()
	task.wait(0.04)
end

refreshLoadingProgress()

local function ensureFolder(path)
	if not isfolder(path) then
		pcall(makefolder, path)
	end
end

local function fileIsValidPng(path)
	if not isfile(path) then
		return false
	end

	if not readfile then
		return true
	end

	local success, content = pcall(readfile, path)
	if not success or not content then
		return false
	end

	return string.sub(content, 1, 4) == "\137PNG"
end

local function downloadImages()
	if not isfolder or not makefolder or not isfile or not writefile then
		setLoadingStatus("Carregando interface...")
		loadingCurrent = 1 + (#ImageFiles * 2)
		refreshLoadingProgress()
		task.wait(0.1)
		return
	end

	setLoadingStatus("Criando pasta VoidByte Hub...")
	ensureFolder(HubFolder)

	setLoadingStatus("Criando pasta Images...")
	ensureFolder(ImagesFolder)
	completeLoadingStep()

	for _, data in ipairs(ImageFiles) do
		local path = ImagesFolder .. "/" .. data.File

		if not fileIsValidPng(path) then
			setLoadingStatus("Baixando " .. data.File .. "...")

			local success, content = pcall(function()
				return game:HttpGet(data.Url)
			end)

			if success and content and string.sub(content, 1, 4) == "\137PNG" then
				setLoadingStatus("Salvando " .. data.File .. "...")
				pcall(writefile, path, content)
			else
				setLoadingStatus("Não foi possível baixar " .. data.File)
			end
		else
			setLoadingStatus("Verificando " .. data.File .. "...")
		end

		completeLoadingStep()

		if getcustomasset and fileIsValidPng(path) then
			setLoadingStatus("Carregando " .. data.File .. "...")

			local success, asset = pcall(getcustomasset, path)
			if success and asset and asset ~= "" then
				Assets[data.Name] = asset
			else
				setLoadingStatus("Usando ícone reserva para " .. data.File)
			end
		else
			setLoadingStatus("Usando ícone reserva para " .. data.File)
		end

		completeLoadingStep()
	end
end

downloadImages()

local loadingLogoImage = addImage(loadingLogo, "Icon", UDim2.new(0, 0, 0, 0), UDim2.new(1, 0, 1, 0), 5)
if loadingLogoImage then
	loadingLogoText.Visible = false
end

setLoadingStatus("Montando interface...")

local gui = new("ScreenGui", {
	Name = "VoidByteHub",
	ResetOnSpawn = false,
	IgnoreGuiInset = true,
	ZIndexBehavior = Enum.ZIndexBehavior.Sibling,
	DisplayOrder = 10
}, playerGui)

local window = new("Frame", {
	Name = "Window",
	AnchorPoint = Vector2.new(0.5, 0.5),
	Position = UDim2.new(0.5, 0, 0.5, 0),
	Size = UDim2.new(0, 640, 0, 410),
	BackgroundTransparency = 1
}, gui)

-- Botão de abrir a UI: só o ícone, sem fundo, arrastável
local miniButton = new("TextButton", {
	Name = "MiniButton",
	AnchorPoint = Vector2.new(0, 0.5),
	Position = UDim2.new(0, 12, 0.5, 0),
	Size = UDim2.new(0, 48, 0, 48),
	BackgroundTransparency = 1,
	BorderSizePixel = 0,
	AutoButtonColor = false,
	Font = Enum.Font.GothamBlack,
	Text = "V",
	TextColor3 = Colors.Cyan,
	TextSize = 28,
	Visible = false,
	ZIndex = 50
}, gui)

local miniIcon = addImage(miniButton, "Icon", UDim2.new(0, 0, 0, 0), UDim2.new(1, 0, 1, 0), 51)
if miniIcon then
	miniButton.Text = ""
end

local function setWindowVisible(value)
	window.Visible = value
	miniButton.Visible = not value
end

local miniDragging = false
local miniDragMoved = false
local miniDragStart = nil
local miniStartPosition = nil

miniButton.InputBegan:Connect(function(input)
	if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
		miniDragging = true
		miniDragMoved = false
		miniDragStart = input.Position
		miniStartPosition = miniButton.Position
	end
end)

UserInputService.InputChanged:Connect(function(input)
	if not miniDragging then
		return
	end

	if input.UserInputType ~= Enum.UserInputType.MouseMovement and input.UserInputType ~= Enum.UserInputType.Touch then
		return
	end

	local delta = input.Position - miniDragStart

	if delta.Magnitude > 6 then
		miniDragMoved = true
	end

	if miniDragMoved then
		local newX = miniStartPosition.X.Offset + delta.X
		local newYOffset = miniStartPosition.Y.Offset + delta.Y

		if camera then
			local viewport = camera.ViewportSize
			newX = math.clamp(newX, 0, math.max(0, viewport.X - 48))

			local centerY = viewport.Y / 2 + newYOffset
			centerY = math.clamp(centerY, 24, math.max(24, viewport.Y - 24))
			newYOffset = centerY - viewport.Y / 2
		end

		miniButton.Position = UDim2.new(0, newX, 0.5, newYOffset)
	end
end)

UserInputService.InputEnded:Connect(function(input)
	if not miniDragging then
		return
	end

	if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
		local wasMoved = miniDragMoved
		miniDragging = false
		miniDragMoved = false

		if not wasMoved then
			setWindowVisible(true)
		end
	end
end)

local uiScale = new("UIScale", {
	Scale = 1
}, window)

local function updateScale()
	if not camera then
		return
	end
	local viewport = camera.ViewportSize
	uiScale.Scale = math.clamp(math.min(viewport.X / 680, viewport.Y / 460), 0.55, 1)
end

if camera then
	camera:GetPropertyChangedSignal("ViewportSize"):Connect(updateScale)
end
updateScale()

local main = new("Frame", {
	Size = UDim2.new(1, 0, 1, 0),
	BackgroundColor3 = Colors.Background,
	BorderSizePixel = 0,
	ClipsDescendants = true,
	ZIndex = 2
}, window)
addCorner(main, 14)
local mainStroke = addStroke(main, Colors.Stroke, 1, 0.45)

-- Barra superior
local topBar = new("Frame", {
	Size = UDim2.new(1, 0, 0, 52),
	BackgroundColor3 = Colors.Panel,
	BorderSizePixel = 0,
	Active = true,
	ZIndex = 3
}, main)

new("Frame", {
	Position = UDim2.new(0, 0, 1, -1),
	Size = UDim2.new(1, 0, 0, 1),
	BackgroundColor3 = Colors.Stroke,
	BackgroundTransparency = 0.65,
	BorderSizePixel = 0,
	ZIndex = 4
}, topBar)

local logo = new("Frame", {
	Position = UDim2.new(0, 14, 0, 9),
	Size = UDim2.new(0, 34, 0, 34),
	BackgroundTransparency = 1,
	ZIndex = 4
}, topBar)

local logoV = new("TextLabel", {
	Size = UDim2.new(1, 0, 1, 0),
	BackgroundTransparency = 1,
	Font = Enum.Font.GothamBlack,
	Text = "V",
	TextColor3 = Colors.Cyan,
	TextSize = 28,
	ZIndex = 5
}, logo)

local logoImage = addImage(logo, "Icon", UDim2.new(0, 0, 0, 0), UDim2.new(1, 0, 1, 0), 6)
if logoImage then
	logoV.Visible = false
end

new("TextLabel", {
	Position = UDim2.new(0, 56, 0, 7),
	Size = UDim2.new(0, 240, 0, 22),
	BackgroundTransparency = 1,
	Font = Enum.Font.GothamBlack,
	Text = "VOIDBYTE HUB",
	TextColor3 = Colors.Text,
	TextSize = 17,
	TextXAlignment = Enum.TextXAlignment.Left,
	ZIndex = 4
}, topBar)

new("TextLabel", {
	Position = UDim2.new(0, 57, 0, 29),
	Size = UDim2.new(0, 240, 0, 14),
	BackgroundTransparency = 1,
	Font = Enum.Font.Gotham,
	Text = "Void Neon Glitch",
	TextColor3 = Colors.SubText,
	TextSize = 11,
	TextXAlignment = Enum.TextXAlignment.Left,
	ZIndex = 4
}, topBar)

local function createWindowButton(text, offsetX, assetName)
	local button = new("TextButton", {
		AnchorPoint = Vector2.new(1, 0),
		Position = UDim2.new(1, offsetX, 0, 10),
		Size = UDim2.new(0, 32, 0, 32),
		BackgroundColor3 = Colors.ElementHover,
		BackgroundTransparency = 1,
		BorderSizePixel = 0,
		AutoButtonColor = false,
		Font = Enum.Font.GothamBold,
		Text = text,
		TextColor3 = Colors.SubText,
		TextSize = 14,
		ZIndex = 5
	}, topBar)
	addCorner(button, 8)

	local icon = addImage(button, assetName, UDim2.new(0.5, -8, 0.5, -8), UDim2.new(0, 16, 0, 16), 6)
	if icon then
		button.Text = ""
	end

	return button
end

local minimizeButton = createWindowButton("-", -96, "Minimize")
local maximizeButton = createWindowButton("□", -54, "Maximize")
local closeButton = createWindowButton("✕", -12, "Close")

for _, button in ipairs({minimizeButton, maximizeButton}) do
	button.MouseEnter:Connect(function()
		button.BackgroundColor3 = Colors.ElementHover
		button.BackgroundTransparency = 0
	end)
	button.MouseLeave:Connect(function()
		button.BackgroundTransparency = 1
	end)
end

closeButton.MouseEnter:Connect(function()
	closeButton.BackgroundColor3 = Color3.fromRGB(70, 22, 38)
	closeButton.BackgroundTransparency = 0
end)

closeButton.MouseLeave:Connect(function()
	closeButton.BackgroundTransparency = 1
end)

-- Lateral e conteúdo
local sidebar = new("Frame", {
	Position = UDim2.new(0, 0, 0, 52),
	Size = UDim2.new(0, 168, 1, -52),
	BackgroundColor3 = Colors.Sidebar,
	BorderSizePixel = 0,
	ZIndex = 3
}, main)

new("Frame", {
	Position = UDim2.new(1, -1, 0, 0),
	Size = UDim2.new(0, 1, 1, 0),
	BackgroundColor3 = Colors.Stroke,
	BackgroundTransparency = 0.7,
	BorderSizePixel = 0,
	ZIndex = 4
}, sidebar)

local content = new("Frame", {
	Position = UDim2.new(0, 168, 0, 52),
	Size = UDim2.new(1, -168, 1, -52),
	BackgroundTransparency = 1,
	ZIndex = 3
}, main)

-- Busca
local searchFrame = new("Frame", {
	Position = UDim2.new(0, 12, 0, 12),
	Size = UDim2.new(1, -24, 0, 36),
	BackgroundColor3 = Colors.Element,
	BackgroundTransparency = 0.25,
	BorderSizePixel = 0,
	ZIndex = 4
}, sidebar)
addCorner(searchFrame, 9)
local searchStroke = addStroke(searchFrame, Colors.Stroke, 1, 0.65)

local searchIcon = addImage(searchFrame, "Search", UDim2.new(0, 10, 0, 10), UDim2.new(0, 16, 0, 16), 6)

local searchBox = new("TextBox", {
	Position = searchIcon and UDim2.new(0, 30, 0, 0) or UDim2.new(0, 12, 0, 0),
	Size = searchIcon and UDim2.new(1, -72, 1, 0) or UDim2.new(1, -54, 1, 0),
	BackgroundTransparency = 1,
	Font = Enum.Font.Gotham,
	Text = "",
	PlaceholderText = "Buscar...",
	PlaceholderColor3 = Colors.SubText,
	TextColor3 = Colors.Text,
	TextSize = 13,
	TextXAlignment = Enum.TextXAlignment.Left,
	ClearTextOnFocus = false,
	ZIndex = 5
}, searchFrame)

searchBox.Focused:Connect(function()
	TweenService:Create(searchStroke, TweenInfo.new(0.15), {Transparency = 0.2}):Play()
end)

searchBox.FocusLost:Connect(function()
	TweenService:Create(searchStroke, TweenInfo.new(0.15), {Transparency = 0.65}):Play()
end)

local filterButton = new("TextButton", {
	AnchorPoint = Vector2.new(1, 0),
	Position = UDim2.new(1, -4, 0, 4),
	Size = UDim2.new(0, 28, 0, 28),
	BackgroundTransparency = 1,
	BorderSizePixel = 0,
	AutoButtonColor = false,
	Font = Enum.Font.GothamBold,
	Text = "≡",
	TextColor3 = Colors.SubText,
	TextSize = 15,
	ZIndex = 6
}, searchFrame)

local filterIcon = addImage(filterButton, "Filter", UDim2.new(0.5, -8, 0.5, -8), UDim2.new(0, 16, 0, 16), 7)
if filterIcon then
	filterButton.Text = ""
end

filterButton.MouseButton1Click:Connect(function()
	searchBox.Text = ""
end)

local tabsFrame = new("Frame", {
	Position = UDim2.new(0, 12, 0, 60),
	Size = UDim2.new(1, -24, 1, -72),
	BackgroundTransparency = 1,
	ZIndex = 4
}, sidebar)

new("UIListLayout", {
	Padding = UDim.new(0, 6),
	SortOrder = Enum.SortOrder.LayoutOrder
}, tabsFrame)

local tabs = {}
local searchable = {}
local expandables = {}
local layoutCounter = 0

local function nextOrder()
	layoutCounter = layoutCounter + 1
	return layoutCounter
end

local function closeOtherExpandables(current)
	for _, entry in ipairs(expandables) do
		if entry ~= current and entry.Close then
			entry.Close()
		end
	end
end

local function activateTab(selected)
	for _, tab in ipairs(tabs) do
		local active = tab == selected
		tab.Active = active
		tab.Page.Visible = active
		tab.Indicator.Visible = active
		tab.Button.BackgroundTransparency = active and 0 or 1
		tab.NameLabel.TextColor3 = active and Colors.Text or Colors.SubText
		tab.Stroke.Transparency = active and 0.65 or 1
	end
end

local function CreateTab(name)
	local button = new("TextButton", {
		Size = UDim2.new(1, 0, 0, 40),
		BackgroundColor3 = Colors.ElementHover,
		BackgroundTransparency = 1,
		BorderSizePixel = 0,
		AutoButtonColor = false,
		Text = "",
		LayoutOrder = nextOrder(),
		ZIndex = 4
	}, tabsFrame)
	addCorner(button, 9)
	local tabStroke = addStroke(button, Colors.Stroke, 1, 1)

	local indicator = new("Frame", {
		Position = UDim2.new(0, 0, 0, 11),
		Size = UDim2.new(0, 3, 0, 18),
		BackgroundColor3 = Colors.Cyan,
		BorderSizePixel = 0,
		Visible = false,
		ZIndex = 6
	}, button)
	addCorner(indicator, 2)

	local nameLabel = new("TextLabel", {
		Position = UDim2.new(0, 16, 0, 0),
		Size = UDim2.new(1, -28, 1, 0),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = name,
		TextColor3 = Colors.SubText,
		TextSize = 13,
		TextXAlignment = Enum.TextXAlignment.Left,
		TextTruncate = Enum.TextTruncate.AtEnd,
		ZIndex = 5
	}, button)

	local page = new("ScrollingFrame", {
		Name = name .. "Page",
		Position = UDim2.new(0, 12, 0, 12),
		Size = UDim2.new(1, -24, 1, -24),
		BackgroundTransparency = 1,
		BorderSizePixel = 0,
		CanvasSize = UDim2.new(0, 0, 0, 0),
		AutomaticCanvasSize = Enum.AutomaticSize.Y,
		ScrollBarThickness = 3,
		ScrollBarImageColor3 = Colors.Purple,
		ScrollingDirection = Enum.ScrollingDirection.Y,
		Visible = false,
		ZIndex = 4
	}, content)

	new("UIListLayout", {
		Padding = UDim.new(0, 10),
		SortOrder = Enum.SortOrder.LayoutOrder
	}, page)

	new("UIPadding", {
		PaddingLeft = UDim.new(0, 2),
		PaddingRight = UDim.new(0, 8),
		PaddingTop = UDim.new(0, 2),
		PaddingBottom = UDim.new(0, 10)
	}, page)

	local tab = {
		Button = button,
		Page = page,
		Indicator = indicator,
		Stroke = tabStroke,
		NameLabel = nameLabel,
		Active = false
	}

	table.insert(tabs, tab)

	button.MouseEnter:Connect(function()
		if not tab.Active then
			button.BackgroundTransparency = 0.55
		end
	end)

	button.MouseLeave:Connect(function()
		if not tab.Active then
			button.BackgroundTransparency = 1
		end
	end)

	button.MouseButton1Click:Connect(function()
		activateTab(tab)
	end)

	if #tabs == 1 then
		activateTab(tab)
	end

	return page
end

local function createElement(page, height, searchName)
	local element = new("Frame", {
		Size = UDim2.new(1, 0, 0, height),
		BackgroundColor3 = Colors.Element,
		BackgroundTransparency = 0.18,
		BorderSizePixel = 0,
		LayoutOrder = nextOrder(),
		ZIndex = 4
	}, page)
	addCorner(element, 11)
	local elementStroke = addStroke(element, Colors.Stroke, 1, 0.82)

	element.MouseEnter:Connect(function()
		TweenService:Create(elementStroke, TweenInfo.new(0.15), {Transparency = 0.5}):Play()
	end)

	element.MouseLeave:Connect(function()
		TweenService:Create(elementStroke, TweenInfo.new(0.15), {Transparency = 0.82}):Play()
	end)

	if searchName then
		element:SetAttribute("SearchName", string.lower(searchName))
		table.insert(searchable, element)
	end

	return element
end

local function CreateSection(page, text)
	local section = new("Frame", {
		Size = UDim2.new(1, 0, 0, 22),
		BackgroundTransparency = 1,
		LayoutOrder = nextOrder(),
		ZIndex = 4
	}, page)

	new("TextLabel", {
		Position = UDim2.new(0, 2, 0, 0),
		Size = UDim2.new(1, -4, 1, 0),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = string.upper(text),
		TextColor3 = Colors.SubText,
		TextSize = 11,
		TextXAlignment = Enum.TextXAlignment.Left,
		ZIndex = 5
	}, section)

	return section
end

local function CreateLabel(page, text)
	text = text or ""

	local lines = math.max(1, math.ceil(#text / 58))
	local height = math.clamp(lines * 18 + 8, 28, 84)

	local element = new("Frame", {
		Size = UDim2.new(1, 0, 0, height),
		BackgroundTransparency = 1,
		BorderSizePixel = 0,
		LayoutOrder = nextOrder(),
		ZIndex = 4
	}, page)

	local label = new("TextLabel", {
		Position = UDim2.new(0, 2, 0, 0),
		Size = UDim2.new(1, -4, 1, 0),
		BackgroundTransparency = 1,
		Font = Enum.Font.Gotham,
		Text = text,
		TextColor3 = Colors.SubText,
		TextSize = 13,
		TextWrapped = true,
		TextXAlignment = Enum.TextXAlignment.Left,
		TextYAlignment = Enum.TextYAlignment.Center,
		ZIndex = 5
	}, element)

	return element, label
end

local function CreateToggle(page, titleText, description, defaultValue, callback)
	callback = callback or function() end
	local element = createElement(page, 54, titleText)

	new("TextLabel", {
		Position = UDim2.new(0, 14, 0, 8),
		Size = UDim2.new(1, -84, 0, 18),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = titleText,
		TextColor3 = Colors.Text,
		TextSize = 14,
		TextXAlignment = Enum.TextXAlignment.Left,
		TextTruncate = Enum.TextTruncate.AtEnd,
		ZIndex = 5
	}, element)

	new("TextLabel", {
		Position = UDim2.new(0, 14, 0, 28),
		Size = UDim2.new(1, -84, 0, 16),
		BackgroundTransparency = 1,
		Font = Enum.Font.Gotham,
		Text = description,
		TextColor3 = Colors.SubText,
		TextSize = 11,
		TextXAlignment = Enum.TextXAlignment.Left,
		TextTruncate = Enum.TextTruncate.AtEnd,
		ZIndex = 5
	}, element)

	local switch = new("Frame", {
		AnchorPoint = Vector2.new(1, 0.5),
		Position = UDim2.new(1, -14, 0.5, 0),
		Size = UDim2.new(0, 46, 0, 24),
		BackgroundColor3 = Color3.fromRGB(25, 32, 55),
		BorderSizePixel = 0,
		ZIndex = 5
	}, element)
	addCorner(switch, 12)
	addStroke(switch, Colors.Stroke, 1, 0.6)
	local switchGradient = addGradient(switch, 0)

	local knob = new("Frame", {
		Position = UDim2.new(0, 3, 0, 3),
		Size = UDim2.new(0, 18, 0, 18),
		BackgroundColor3 = Color3.fromRGB(150, 160, 185),
		BorderSizePixel = 0,
		ZIndex = 6
	}, switch)
	addCorner(knob, 9)

	local checkIcon = addImage(knob, "Checkmark", UDim2.new(0.5, -6, 0.5, -6), UDim2.new(0, 12, 0, 12), 7)
	local state = defaultValue == true

	local function render(animate)
		switchGradient.Enabled = state
		switch.BackgroundColor3 = state and Color3.new(1, 1, 1) or Color3.fromRGB(25, 32, 55)

		if checkIcon then
			checkIcon.Visible = state
		end

		local knobPosition = state and UDim2.new(0, 25, 0, 3) or UDim2.new(0, 3, 0, 3)
		local knobColor = state and Color3.new(1, 1, 1) or Color3.fromRGB(150, 160, 185)

		if animate then
			TweenService:Create(knob, TweenInfo.new(0.18, Enum.EasingStyle.Quad, Enum.EasingDirection.Out), {
				Position = knobPosition,
				BackgroundColor3 = knobColor
			}):Play()
		else
			knob.Position = knobPosition
			knob.BackgroundColor3 = knobColor
		end
	end

	render(false)

	local click = new("TextButton", {
		Size = UDim2.new(1, 0, 1, 0),
		BackgroundTransparency = 1,
		AutoButtonColor = false,
		Text = "",
		ZIndex = 10
	}, element)

	click.MouseButton1Click:Connect(function()
		state = not state
		render(true)
		task.spawn(callback, state)
	end)

	return element
end

local function CreateButton(page, titleText, callback)
	callback = callback or function() end
	local element = createElement(page, 44, titleText)

	new("TextLabel", {
		Position = UDim2.new(0, 14, 0, 0),
		Size = UDim2.new(1, -54, 1, 0),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = titleText,
		TextColor3 = Colors.Text,
		TextSize = 14,
		TextXAlignment = Enum.TextXAlignment.Left,
		TextTruncate = Enum.TextTruncate.AtEnd,
		ZIndex = 5
	}, element)

	new("TextLabel", {
		AnchorPoint = Vector2.new(1, 0),
		Position = UDim2.new(1, -14, 0, 0),
		Size = UDim2.new(0, 24, 1, 0),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = "›",
		TextColor3 = Colors.SubText,
		TextSize = 22,
		ZIndex = 5
	}, element)

	local click = new("TextButton", {
		Size = UDim2.new(1, 0, 1, 0),
		BackgroundTransparency = 1,
		AutoButtonColor = false,
		Text = "",
		ZIndex = 10
	}, element)

	click.MouseEnter:Connect(function()
		element.BackgroundColor3 = Colors.ElementHover
	end)

	click.MouseLeave:Connect(function()
		element.BackgroundColor3 = Colors.Element
	end)

	click.MouseButton1Click:Connect(function()
		task.spawn(callback)
	end)

	return element
end

local function CreateSlider(page, titleText, minValue, maxValue, defaultValue, callback)
	callback = callback or function() end
	local element = createElement(page, 66, titleText)
	local startPercent = (defaultValue - minValue) / (maxValue - minValue)

	new("TextLabel", {
		Position = UDim2.new(0, 14, 0, 9),
		Size = UDim2.new(1, -84, 0, 18),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = titleText,
		TextColor3 = Colors.Text,
		TextSize = 14,
		TextXAlignment = Enum.TextXAlignment.Left,
		TextTruncate = Enum.TextTruncate.AtEnd,
		ZIndex = 5
	}, element)

	local valueLabel = new("TextLabel", {
		AnchorPoint = Vector2.new(1, 0),
		Position = UDim2.new(1, -14, 0, 9),
		Size = UDim2.new(0, 60, 0, 18),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = tostring(defaultValue),
		TextColor3 = Colors.Cyan,
		TextSize = 14,
		TextXAlignment = Enum.TextXAlignment.Right,
		ZIndex = 5
	}, element)

	local track = new("Frame", {
		Position = UDim2.new(0, 14, 0, 42),
		Size = UDim2.new(1, -28, 0, 6),
		BackgroundColor3 = Color3.fromRGB(25, 32, 55),
		BorderSizePixel = 0,
		Active = true,
		ZIndex = 5
	}, element)
	addCorner(track, 3)

	local fill = new("Frame", {
		Size = UDim2.new(startPercent, 0, 1, 0),
		BackgroundColor3 = Color3.new(1, 1, 1),
		BorderSizePixel = 0,
		ZIndex = 6
	}, track)
	addCorner(fill, 3)
	addGradient(fill, 0)

	local knob = new("Frame", {
		AnchorPoint = Vector2.new(0.5, 0.5),
		Position = UDim2.new(startPercent, 0, 0.5, 0),
		Size = UDim2.new(0, 14, 0, 14),
		BackgroundColor3 = Color3.new(1, 1, 1),
		BorderSizePixel = 0,
		ZIndex = 7
	}, track)
	addCorner(knob, 7)
	addStroke(knob, Colors.Cyan, 1, 0.25)

	local dragging = false

	local function updateFromX(x)
		local percent = math.clamp((x - track.AbsolutePosition.X) / track.AbsoluteSize.X, 0, 1)
		local value = math.floor(minValue + (maxValue - minValue) * percent + 0.5)
		local valuePercent = (value - minValue) / (maxValue - minValue)

		fill.Size = UDim2.new(valuePercent, 0, 1, 0)
		knob.Position = UDim2.new(valuePercent, 0, 0.5, 0)
		valueLabel.Text = tostring(value)
		task.spawn(callback, value)
	end

	track.InputBegan:Connect(function(input)
		if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
			dragging = true
			updateFromX(input.Position.X)
		end
	end)

	UserInputService.InputChanged:Connect(function(input)
		if dragging and (input.UserInputType == Enum.UserInputType.MouseMovement or input.UserInputType == Enum.UserInputType.Touch) then
			updateFromX(input.Position.X)
		end
	end)

	UserInputService.InputEnded:Connect(function(input)
		if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
			dragging = false
		end
	end)

	return element
end

local function CreateDropdown(page, titleText, options, defaultValue, callback)
	callback = callback or function() end
	options = options or {}

	local selected = defaultValue or options[1] or "Selecionar"
	local listHeight = math.clamp(#options * 40 + 6, 46, 196)
	local expandedHeight = 62 + listHeight + 12

	local element = createElement(page, 54, titleText)
	element.ClipsDescendants = true

	new("TextLabel", {
		Position = UDim2.new(0, 14, 0, 0),
		Size = UDim2.new(1, -170, 0, 54),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = titleText,
		TextColor3 = Colors.Text,
		TextSize = 14,
		TextXAlignment = Enum.TextXAlignment.Left,
		TextTruncate = Enum.TextTruncate.AtEnd,
		ZIndex = 5
	}, element)

	local pill = new("Frame", {
		AnchorPoint = Vector2.new(1, 0.5),
		Position = UDim2.new(1, -14, 0, 27),
		Size = UDim2.new(0, 140, 0, 30),
		BackgroundColor3 = Colors.ElementHover,
		BackgroundTransparency = 0.35,
		BorderSizePixel = 0,
		ZIndex = 5
	}, element)
	addCorner(pill, 8)
	addStroke(pill, Colors.Stroke, 1, 0.7)

	local selectedLabel = new("TextLabel", {
		Position = UDim2.new(0, 10, 0, 0),
		Size = UDim2.new(1, -34, 1, 0),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = selected,
		TextColor3 = Colors.Text,
		TextSize = 12,
		TextXAlignment = Enum.TextXAlignment.Left,
		TextTruncate = Enum.TextTruncate.AtEnd,
		ZIndex = 6
	}, pill)

	local chevron = new("TextLabel", {
		AnchorPoint = Vector2.new(1, 0.5),
		Position = UDim2.new(1, -8, 0.5, 0),
		Size = UDim2.new(0, 18, 0, 18),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = "▼",
		TextColor3 = Colors.SubText,
		TextSize = 9,
		ZIndex = 6
	}, pill)

	local panel = new("ScrollingFrame", {
		Visible = false,
		Position = UDim2.new(0, 14, 0, 62),
		Size = UDim2.new(1, -28, 0, listHeight),
		BackgroundColor3 = Colors.Sidebar,
		BackgroundTransparency = 0.05,
		BorderSizePixel = 0,
		CanvasSize = UDim2.new(0, 0, 0, 0),
		AutomaticCanvasSize = Enum.AutomaticSize.Y,
		ScrollBarThickness = 3,
		ScrollBarImageColor3 = Colors.Purple,
		ScrollingDirection = Enum.ScrollingDirection.Y,
		ZIndex = 5
	}, element)
	addCorner(panel, 10)
	addStroke(panel, Colors.Stroke, 1, 0.75)

	new("UIListLayout", {
		Padding = UDim.new(0, 6),
		SortOrder = Enum.SortOrder.LayoutOrder
	}, panel)

	new("UIPadding", {
		PaddingLeft = UDim.new(0, 6),
		PaddingRight = UDim.new(0, 6),
		PaddingTop = UDim.new(0, 6),
		PaddingBottom = UDim.new(0, 6)
	}, panel)

	local optionButtons = {}
	local open = false
	local entry = {}

	local function setOpen(value)
		open = value
		chevron.Text = open and "▲" or "▼"

		if open then
			panel.Visible = true
		end

		local targetHeight = open and expandedHeight or 54
		local tween = TweenService:Create(element, TweenInfo.new(0.25, Enum.EasingStyle.Quad, Enum.EasingDirection.Out), {
			Size = UDim2.new(1, 0, 0, targetHeight)
		})
		tween:Play()

		if not open then
			task.spawn(function()
				tween.Completed:Wait()
				if not open then
					panel.Visible = false
				end
			end)
		end
	end

	entry.Close = function()
		if open then
			setOpen(false)
		end
	end
	table.insert(expandables, entry)

	local function refreshOptions()
		selectedLabel.Text = selected

		for _, item in ipairs(optionButtons) do
			local isSelected = item.Value == selected
			item.Button.BackgroundTransparency = isSelected and 0 or 0.45
			item.Label.TextColor3 = isSelected and Colors.Text or Colors.SubText

			if item.CheckIcon then
				item.CheckIcon.Visible = isSelected
			end
		end
	end

	for index, option in ipairs(options) do
		local optionButton = new("TextButton", {
			Size = UDim2.new(1, 0, 0, 34),
			BackgroundColor3 = Colors.ElementHover,
			BackgroundTransparency = 0.45,
			BorderSizePixel = 0,
			AutoButtonColor = false,
			Text = "",
			LayoutOrder = index,
			ZIndex = 6
		}, panel)
		addCorner(optionButton, 8)
		addStroke(optionButton, Colors.Stroke, 1, 0.85)

		local optionLabel = new("TextLabel", {
			Position = UDim2.new(0, 12, 0, 0),
			Size = UDim2.new(1, -44, 1, 0),
			BackgroundTransparency = 1,
			Font = Enum.Font.GothamBold,
			Text = option,
			TextColor3 = Colors.SubText,
			TextSize = 13,
			TextXAlignment = Enum.TextXAlignment.Left,
			TextTruncate = Enum.TextTruncate.AtEnd,
			ZIndex = 7
		}, optionButton)

		local checkIcon = addImage(optionButton, "Checkmark", UDim2.new(1, -26, 0.5, -8), UDim2.new(0, 16, 0, 16), 8)
		if checkIcon then
			checkIcon.Visible = false
		end

		table.insert(optionButtons, {
			Value = option,
			Button = optionButton,
			Label = optionLabel,
			CheckIcon = checkIcon
		})

		optionButton.MouseButton1Click:Connect(function()
			selected = option
			refreshOptions()
			setOpen(false)
			task.spawn(callback, selected)
		end)
	end

	refreshOptions()

	local headerClick = new("TextButton", {
		Position = UDim2.new(0, 0, 0, 0),
		Size = UDim2.new(1, 0, 0, 54),
		BackgroundTransparency = 1,
		AutoButtonColor = false,
		Text = "",
		ZIndex = 10
	}, element)

	headerClick.MouseButton1Click:Connect(function()
		if open then
			setOpen(false)
		else
			closeOtherExpandables(entry)
			setOpen(true)
		end
	end)

	return element
end

local function CreateColorPicker(page, titleText, defaultColor, callback)
	callback = callback or function() end
	defaultColor = defaultColor or Colors.Cyan

	local hue, saturation, value = defaultColor:ToHSV()
	local expandedHeight = 62 + 168 + 12

	local element = createElement(page, 54, titleText)
	element.ClipsDescendants = true

	new("TextLabel", {
		Position = UDim2.new(0, 14, 0, 0),
		Size = UDim2.new(1, -120, 0, 54),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = titleText,
		TextColor3 = Colors.Text,
		TextSize = 14,
		TextXAlignment = Enum.TextXAlignment.Left,
		TextTruncate = Enum.TextTruncate.AtEnd,
		ZIndex = 5
	}, element)

	local headerPreview = new("Frame", {
		AnchorPoint = Vector2.new(1, 0.5),
		Position = UDim2.new(1, -42, 0, 27),
		Size = UDim2.new(0, 54, 0, 26),
		BackgroundColor3 = defaultColor,
		BorderSizePixel = 0,
		ZIndex = 5
	}, element)
	addCorner(headerPreview, 7)
	addStroke(headerPreview, Color3.new(1, 1, 1), 1, 0.7)

	local chevron = new("TextLabel", {
		AnchorPoint = Vector2.new(1, 0.5),
		Position = UDim2.new(1, -12, 0, 27),
		Size = UDim2.new(0, 20, 0, 20),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = "▼",
		TextColor3 = Colors.SubText,
		TextSize = 9,
		ZIndex = 5
	}, element)

	local panel = new("Frame", {
		Visible = false,
		Position = UDim2.new(0, 14, 0, 62),
		Size = UDim2.new(1, -28, 0, 168),
		BackgroundColor3 = Colors.Sidebar,
		BackgroundTransparency = 0.05,
		BorderSizePixel = 0,
		ClipsDescendants = true,
		ZIndex = 5
	}, element)
	addCorner(panel, 10)
	addStroke(panel, Colors.Stroke, 1, 0.75)

	local svSquare = new("Frame", {
		Position = UDim2.new(0, 12, 0, 12),
		Size = UDim2.new(0, 220, 0, 118),
		BackgroundColor3 = Color3.fromHSV(hue, 1, 1),
		BorderSizePixel = 0,
		Active = true,
		ZIndex = 6
	}, panel)
	addCorner(svSquare, 9)
	addStroke(svSquare, Color3.new(1, 1, 1), 1, 0.85)

	local whiteOverlay = new("Frame", {
		Size = UDim2.new(1, 0, 1, 0),
		BackgroundColor3 = Color3.new(1, 1, 1),
		BorderSizePixel = 0,
		ZIndex = 7
	}, svSquare)
	addCorner(whiteOverlay, 9)
	new("UIGradient", {
		Rotation = 0,
		Transparency = NumberSequence.new({
			NumberSequenceKeypoint.new(0, 0),
			NumberSequenceKeypoint.new(1, 1)
		})
	}, whiteOverlay)

	local blackOverlay = new("Frame", {
		Size = UDim2.new(1, 0, 1, 0),
		BackgroundColor3 = Color3.new(0, 0, 0),
		BorderSizePixel = 0,
		ZIndex = 8
	}, svSquare)
	addCorner(blackOverlay, 9)
	new("UIGradient", {
		Rotation = 90,
		Transparency = NumberSequence.new({
			NumberSequenceKeypoint.new(0, 1),
			NumberSequenceKeypoint.new(1, 0)
		})
	}, blackOverlay)

	local svCursor = new("Frame", {
		AnchorPoint = Vector2.new(0.5, 0.5),
		Position = UDim2.new(saturation, 0, 1 - value, 0),
		Size = UDim2.new(0, 16, 0, 16),
		BackgroundColor3 = Color3.new(1, 1, 1),
		BackgroundTransparency = 1,
		BorderSizePixel = 0,
		ZIndex = 9
	}, svSquare)
	addCorner(svCursor, 8)
	addStroke(svCursor, Color3.new(1, 1, 1), 2, 0)

	new("Frame", {
		AnchorPoint = Vector2.new(0.5, 0.5),
		Position = UDim2.new(0.5, 0, 0.5, 0),
		Size = UDim2.new(0, 4, 0, 4),
		BackgroundColor3 = Color3.new(1, 1, 1),
		BorderSizePixel = 0,
		ZIndex = 10
	}, svCursor)

	local hueBar = new("Frame", {
		Position = UDim2.new(0, 12, 0, 142),
		Size = UDim2.new(0, 220, 0, 14),
		BackgroundColor3 = Color3.new(1, 1, 1),
		BorderSizePixel = 0,
		Active = true,
		ZIndex = 6
	}, panel)
	addCorner(hueBar, 7)
	addStroke(hueBar, Color3.new(1, 1, 1), 1, 0.85)

	new("UIGradient", {
		Rotation = 0,
		Color = ColorSequence.new({
			ColorSequenceKeypoint.new(0, Color3.fromRGB(255, 0, 0)),
			ColorSequenceKeypoint.new(0.17, Color3.fromRGB(255, 255, 0)),
			ColorSequenceKeypoint.new(0.33, Color3.fromRGB(0, 255, 0)),
			ColorSequenceKeypoint.new(0.5, Color3.fromRGB(0, 255, 255)),
			ColorSequenceKeypoint.new(0.67, Color3.fromRGB(0, 0, 255)),
			ColorSequenceKeypoint.new(0.83, Color3.fromRGB(255, 0, 255)),
			ColorSequenceKeypoint.new(1, Color3.fromRGB(255, 0, 0))
		})
	}, hueBar)

	local hueCursor = new("Frame", {
		AnchorPoint = Vector2.new(0.5, 0.5),
		Position = UDim2.new(hue, 0, 0.5, 0),
		Size = UDim2.new(0, 18, 0, 18),
		BackgroundColor3 = Color3.fromHSV(hue, 1, 1),
		BorderSizePixel = 0,
		ZIndex = 8
	}, hueBar)
	addCorner(hueCursor, 9)
	addStroke(hueCursor, Color3.new(1, 1, 1), 2, 0)

	local preview = new("Frame", {
		Position = UDim2.new(0, 244, 0, 12),
		Size = UDim2.new(1, -256, 0, 44),
		BackgroundColor3 = defaultColor,
		BorderSizePixel = 0,
		ZIndex = 6
	}, panel)
	addCorner(preview, 9)
	addStroke(preview, Color3.new(1, 1, 1), 1, 0.7)

	local hexLabel = new("TextLabel", {
		Position = UDim2.new(0, 244, 0, 62),
		Size = UDim2.new(1, -256, 0, 18),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = "#00F5FF",
		TextColor3 = Colors.Text,
		TextSize = 14,
		TextXAlignment = Enum.TextXAlignment.Left,
		ZIndex = 6
	}, panel)

	local rgbLabel = new("TextLabel", {
		Position = UDim2.new(0, 244, 0, 82),
		Size = UDim2.new(1, -256, 0, 16),
		BackgroundTransparency = 1,
		Font = Enum.Font.Gotham,
		Text = "RGB 0, 245, 255",
		TextColor3 = Colors.SubText,
		TextSize = 11,
		TextXAlignment = Enum.TextXAlignment.Left,
		ZIndex = 6
	}, panel)

	new("TextLabel", {
		Position = UDim2.new(0, 244, 0, 106),
		Size = UDim2.new(1, -256, 0, 16),
		BackgroundTransparency = 1,
		Font = Enum.Font.GothamBold,
		Text = "Cores rápidas",
		TextColor3 = Colors.SubText,
		TextSize = 10,
		TextXAlignment = Enum.TextXAlignment.Left,
		ZIndex = 6
	}, panel)

	local function render(fireCallback)
		local color = Color3.fromHSV(hue, saturation, value)

		svSquare.BackgroundColor3 = Color3.fromHSV(hue, 1, 1)
		svCursor.Position = UDim2.new(saturation, 0, 1 - value, 0)
		hueCursor.Position = UDim2.new(hue, 0, 0.5, 0)
		hueCursor.BackgroundColor3 = Color3.fromHSV(hue, 1, 1)
		preview.BackgroundColor3 = color
		headerPreview.BackgroundColor3 = color

		local r = math.floor(color.R * 255 + 0.5)
		local g = math.floor(color.G * 255 + 0.5)
		local b = math.floor(color.B * 255 + 0.5)

		hexLabel.Text = string.format("#%02X%02X%02X", r, g, b)
		rgbLabel.Text = string.format("RGB %d, %d, %d", r, g, b)

		if fireCallback then
			task.spawn(callback, color)
		end
	end

	local presetsFrame = new("Frame", {
		Position = UDim2.new(0, 244, 0, 126),
		Size = UDim2.new(1, -256, 0, 26),
		BackgroundTransparency = 1,
		ZIndex = 6
	}, panel)

	new("UIListLayout", {
		FillDirection = Enum.FillDirection.Horizontal,
		Padding = UDim.new(0, 5),
		SortOrder = Enum.SortOrder.LayoutOrder
	}, presetsFrame)

	local presetColors = {
		Colors.Cyan,
		Colors.Blue,
		Colors.Purple,
		Color3.fromRGB(255, 45, 149),
		Color3.fromRGB(0, 255, 170),
		Color3.new(1, 1, 1)
	}

	for index, presetColor in ipairs(presetColors) do
		local presetButton = new("TextButton", {
			Size = UDim2.new(0, 20, 0, 20),
			BackgroundColor3 = presetColor,
			BorderSizePixel = 0,
			AutoButtonColor = false,
			Text = "",
			LayoutOrder = index,
			ZIndex = 7
		}, presetsFrame)
		addCorner(presetButton, 10)
		addStroke(presetButton, Color3.new(1, 1, 1), 1, 0.8)

		presetButton.MouseButton1Click:Connect(function()
			hue, saturation, value = presetColor:ToHSV()
			render(true)
		end)
	end

	local draggingSV = false
	local draggingHue = false

	local function updateSV(x, y)
		saturation = math.clamp((x - svSquare.AbsolutePosition.X) / svSquare.AbsoluteSize.X, 0, 1)
		value = 1 - math.clamp((y - svSquare.AbsolutePosition.Y) / svSquare.AbsoluteSize.Y, 0, 1)
		render(true)
	end

	local function updateHue(x)
		hue = math.clamp((x - hueBar.AbsolutePosition.X) / hueBar.AbsoluteSize.X, 0, 1)
		render(true)
	end

	svSquare.InputBegan:Connect(function(input)
		if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
			draggingSV = true
			updateSV(input.Position.X, input.Position.Y)
		end
	end)

	hueBar.InputBegan:Connect(function(input)
		if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
			draggingHue = true
			updateHue(input.Position.X)
		end
	end)

	UserInputService.InputChanged:Connect(function(input)
		if input.UserInputType == Enum.UserInputType.MouseMovement or input.UserInputType == Enum.UserInputType.Touch then
			if draggingSV then
				updateSV(input.Position.X, input.Position.Y)
			end
			if draggingHue then
				updateHue(input.Position.X)
			end
		end
	end)

	UserInputService.InputEnded:Connect(function(input)
		if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
			draggingSV = false
			draggingHue = false
		end
	end)

	local open = false
	local entry = {}

	local function setOpen(value)
		open = value
		chevron.Text = open and "▲" or "▼"

		if open then
			panel.Visible = true
		end

		local targetHeight = open and expandedHeight or 54
		local tween = TweenService:Create(element, TweenInfo.new(0.25, Enum.EasingStyle.Quad, Enum.EasingDirection.Out), {
			Size = UDim2.new(1, 0, 0, targetHeight)
		})
		tween:Play()

		if not open then
			task.spawn(function()
				tween.Completed:Wait()
				if not open then
					panel.Visible = false
				end
			end)
		end
	end

	entry.Close = function()
		if open then
			setOpen(false)
		end
	end
	table.insert(expandables, entry)

	local headerClick = new("TextButton", {
		Position = UDim2.new(0, 0, 0, 0),
		Size = UDim2.new(1, 0, 0, 54),
		BackgroundTransparency = 1,
		AutoButtonColor = false,
		Text = "",
		ZIndex = 10
	}, element)

	headerClick.MouseButton1Click:Connect(function()
		if open then
			setOpen(false)
		else
			closeOtherExpandables(entry)
			setOpen(true)
		end
	end)

	render(false)

	return element
end

searchBox:GetPropertyChangedSignal("Text"):Connect(function()
	local query = string.lower(searchBox.Text)
	for _, element in ipairs(searchable) do
		local name = element:GetAttribute("SearchName") or ""
		element.Visible = query == "" or string.find(name, query, 1, true) ~= nil
	end
end)

-- Arrastar a janela
local draggingWindow = false
local dragStart
local windowStart

topBar.InputBegan:Connect(function(input)
	if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
		draggingWindow = true
		dragStart = input.Position
		windowStart = window.Position
	end
end)

UserInputService.InputChanged:Connect(function(input)
	if draggingWindow and (input.UserInputType == Enum.UserInputType.MouseMovement or input.UserInputType == Enum.UserInputType.Touch) then
		local delta = input.Position - dragStart
		window.Position = UDim2.new(
			windowStart.X.Scale,
			windowStart.X.Offset + delta.X,
			windowStart.Y.Scale,
			windowStart.Y.Offset + delta.Y
		)
	end
end)

UserInputService.InputEnded:Connect(function(input)
	if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
		draggingWindow = false
	end
end)

local minimized = false
local maximized = false
local normalSize = UDim2.new(0, 640, 0, 410)

minimizeButton.MouseButton1Click:Connect(function()
	minimized = not minimized
	sidebar.Visible = not minimized
	content.Visible = not minimized

	local targetSize
	if minimized then
		targetSize = UDim2.new(0, window.Size.X.Offset, 0, 52)
	else
		targetSize = maximized and UDim2.new(0, 820, 0, 520) or normalSize
	end

	TweenService:Create(window, TweenInfo.new(0.25, Enum.EasingStyle.Quad, Enum.EasingDirection.Out), {
		Size = targetSize
	}):Play()
end)

maximizeButton.MouseButton1Click:Connect(function()
	if minimized then
		return
	end

	maximized = not maximized
	local targetSize = maximized and UDim2.new(0, 820, 0, 520) or normalSize

	TweenService:Create(window, TweenInfo.new(0.25, Enum.EasingStyle.Quad, Enum.EasingDirection.Out), {
		Size = targetSize
	}):Play()
end)

closeButton.MouseButton1Click:Connect(function()
	setWindowVisible(false)
end)

UserInputService.InputBegan:Connect(function(input, gameProcessed)
	if gameProcessed then
		return
	end

	if input.KeyCode == Enum.KeyCode.RightShift then
		setWindowVisible(not window.Visible)
	end
end)

-- Exemplo de uso
local principal = CreateTab("Principal")
local visual = CreateTab("Visual")
local mundo = CreateTab("Mundo")
local ajustes = CreateTab("Ajustes")

CreateSection(principal, "Geral")
CreateLabel(principal, "Bem-vindo ao VoidByte Hub.")

CreateToggle(principal, "Ativar função", "Exemplo de toggle do hub", false, function(value)
end)

CreateButton(principal, "Executar ação", function()
end)

CreateSlider(principal, "Intensidade", 0, 100, 65, function(value)
end)

CreateDropdown(principal, "Modo", {"Void Neon", "Ciano", "Roxo Violeta", "Azul Profundo"}, "Void Neon", function(value)
end)

CreateColorPicker(principal, "Cor de destaque", Colors.Cyan, function(color)
	mainStroke.Color = color
end)

CreateSection(visual, "Interface")
CreateLabel(visual, "Ajustes simples do visual da janela.")

CreateToggle(visual, "Mostrar contorno", "Mostra a borda da janela", true, function(value)
	mainStroke.Transparency = value and 0.45 or 1
end)

CreateSlider(visual, "Transparência", 0, 40, 0, function(value)
	main.BackgroundTransparency = value / 100
	topBar.BackgroundTransparency = value / 150
	sidebar.BackgroundTransparency = value / 150
end)

CreateDropdown(visual, "Tema", {"Void Neon", "Escuro", "Roxo"}, "Void Neon", function(value)
end)

CreateSection(mundo, "Opções")
CreateLabel(mundo, "Opções gerais da aba Mundo.")

CreateToggle(mundo, "Mostrar marcações", "Exemplo de opção da aba Mundo", false, function(value)
end)

CreateDropdown(mundo, "Estilo das marcações", {"Neon", "Simples", "Detalhado"}, "Neon", function(value)
end)

CreateButton(mundo, "Atualizar lista", function()
end)

CreateSection(ajustes, "Janela")
CreateLabel(ajustes, "Ajustes da janela e da qualidade.")

CreateDropdown(ajustes, "Qualidade", {"Baixa", "Média", "Alta", "Ultra"}, "Alta", function(value)
end)

CreateButton(ajustes, "Fechar interface", function()
	setWindowVisible(false)
end)

activateTab(tabs[1])

completeLoadingStep()
setLoadingStatus("Finalizando...")
task.wait(0.15)
completeLoadingStep()
setLoadingStatus("Pronto!")
task.wait(0.3)

if loadingScaleConnection then
	loadingScaleConnection:Disconnect()
end

TweenService:Create(loadingBackground, TweenInfo.new(0.3, Enum.EasingStyle.Quad, Enum.EasingDirection.Out), {
	BackgroundTransparency = 1
}):Play()

TweenService:Create(loadingCard, TweenInfo.new(0.3, Enum.EasingStyle.Quad, Enum.EasingDirection.Out), {
	GroupTransparency = 1
}):Play()

task.wait(0.32)
loadingGui:Destroy()
