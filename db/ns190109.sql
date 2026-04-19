CREATE DATABASE [PackageTransportSystem]
go

USE [PackageTransportSystem]
go

CREATE TABLE [Administrator]
( 
	[IdAdm]              integer  NOT NULL 
)
go

CREATE TABLE [City]
( 
	[IdCity]             integer  IDENTITY ( 1,1 )  NOT NULL ,
	[Name]               varchar(100)  NOT NULL ,
	[PostalCode]         varchar(100)  NOT NULL 
)
go

CREATE TABLE [Courier]
( 
	[IdCour]             integer  NOT NULL ,
	[IdVeh]              integer  NOT NULL ,
	[DeliveredPackagesNum] integer  NOT NULL 
	CONSTRAINT [ZeroValue_1053872518]
		 DEFAULT  0
	CONSTRAINT [GreaterThanOrEqualToZero_1027051451]
		CHECK  ( DeliveredPackagesNum >= 0 ),
	[Profit]             decimal(10,3)  NOT NULL 
	CONSTRAINT [ZeroValue_353073242]
		 DEFAULT  0,
	[Status]             integer  NOT NULL 
	CONSTRAINT [ZeroValue_588937548]
		 DEFAULT  0
	CONSTRAINT [StatusValidationRule_848049055]
		CHECK  ( Status IN (0, 1) )
)
go

CREATE TABLE [CourierRequest]
( 
	[IdCourReq]          integer  IDENTITY ( 1,1 )  NOT NULL ,
	[IdUser]             integer  NOT NULL ,
	[IdVeh]              integer  NOT NULL 
)
go

CREATE TABLE [District]
( 
	[IdDis]              integer  IDENTITY ( 1,1 )  NOT NULL ,
	[XCoordinate]        integer  NOT NULL ,
	[YCoordinate]        integer  NOT NULL ,
	[IdCity]             integer  NOT NULL ,
	[Name]               varchar(100)  NOT NULL 
)
go

CREATE TABLE [Drive]
( 
	[IdDrive]            integer  IDENTITY ( 1,1 )  NOT NULL ,
	[IdCour]             integer  NOT NULL ,
	[StartTime]          datetime  NOT NULL ,
	[EndTime]            datetime  NULL ,
	[TotalDeliveryPrice] decimal(10,3)  NOT NULL 
	CONSTRAINT [ZeroValue_441986622]
		 DEFAULT  0
	CONSTRAINT [GreaterThanOrEqualToZero_2057566114]
		CHECK  ( TotalDeliveryPrice >= 0 ),
	[TotalFuelConsumption] decimal(10,3)  NOT NULL 
	CONSTRAINT [ZeroValue_143368861]
		 DEFAULT  0
	CONSTRAINT [GreaterThanOrEqualToZero_644732138]
		CHECK  ( TotalFuelConsumption >= 0 ),
	[TotalDeliveredPackagesNum] integer  NOT NULL 
	CONSTRAINT [ZeroValue_2097618156]
		 DEFAULT  0
	CONSTRAINT [GreaterThanOrEqualToZero_688301713]
		CHECK  ( TotalDeliveredPackagesNum >= 0 ),
	[XCoord]             integer  NULL ,
	[YCoord]             integer  NULL 
)
go

CREATE TABLE [Package]
( 
	[IdPack]             integer  IDENTITY ( 1,1 )  NOT NULL ,
	[IdUser]             integer  NOT NULL ,
	[IdDisFrom]          integer  NOT NULL ,
	[IdDisTo]            integer  NOT NULL ,
	[PackageType]        integer  NOT NULL 
	CONSTRAINT [PackageTypeValidationRule_56708426]
		CHECK  ( PackageType IN (0, 1, 2) ),
	[PackageWeight]      decimal(10,3)  NOT NULL 
	CONSTRAINT [GreaterThanOrEqualToZero_910783056]
		CHECK  ( PackageWeight >= 0 ),
	[DeliveryStatus]     integer  NOT NULL 
	CONSTRAINT [ZeroValue_422688482]
		 DEFAULT  0
	CONSTRAINT [DeliveryStatusValidationRule_1071987119]
		CHECK  ( DeliveryStatus IN (0, 1, 2, 3) ),
	[DeliveryPrice]      decimal(10,3)  NULL 
	CONSTRAINT [GreaterThanOrEqualToZero_1096912181]
		CHECK  ( DeliveryPrice >= 0 ),
	[AcceptanceTime]     datetime  NULL ,
	[IdCour]             integer  NULL 
)
go

CREATE TABLE [TransportOffer]
( 
	[IdTranOff]          integer  IDENTITY ( 1,1 )  NOT NULL ,
	[IdPack]             integer  NOT NULL ,
	[IdCour]             integer  NULL ,
	[DeliveryPricePercentage] decimal(10,3)  NOT NULL 
	CONSTRAINT [GreaterThanOrEqualToZero_599597180]
		CHECK  ( DeliveryPricePercentage >= 0 )
)
go

CREATE TABLE [User]
( 
	[IdUser]             integer  IDENTITY ( 1,1 )  NOT NULL ,
	[FirstName]          varchar(100)  NOT NULL 
	CONSTRAINT [FirstNameValidationRule_1986820163]
		CHECK  ( FirstName LIKE '[A-Z][a-z]%' ),
	[LastName]           varchar(100)  NOT NULL 
	CONSTRAINT [LastNameValidationRule_1517166991]
		CHECK  ( LastName LIKE '[A-Z][a-z]%' ),
	[Username]           varchar(100)  NOT NULL ,
	[SentPackagesNum]    integer  NOT NULL 
	CONSTRAINT [ZeroValue_1878388443]
		 DEFAULT  0
	CONSTRAINT [GreaterThanOrEqualToZero_402232675]
		CHECK  ( SentPackagesNum >= 0 ),
	[Password]           varchar(100)  NOT NULL 
	CONSTRAINT [PasswordValidationRule_1684700075]
		CHECK  ( LEN(Password) >= 8 AND Password LIKE '%[A-Za-z0-9]%' )
)
go

CREATE TABLE [Vehicle]
( 
	[IdVeh]              integer  IDENTITY ( 1,1 )  NOT NULL ,
	[LicencePlateNumber] varchar(100)  NOT NULL ,
	[FuelType]           integer  NOT NULL 
	CONSTRAINT [FuelTypeValidationRule_1330039251]
		CHECK  ( FuelType IN (0, 1, 2) ),
	[FuelConsumption]    decimal(10,3)  NOT NULL 
	CONSTRAINT [GreaterThanOrEqualToZero_1948449245]
		CHECK  ( FuelConsumption >= 0 )
)
go

ALTER TABLE [Administrator]
	ADD CONSTRAINT [XPKAdministrator] PRIMARY KEY  CLUSTERED ([IdAdm] ASC)
go

ALTER TABLE [City]
	ADD CONSTRAINT [XPKCity] PRIMARY KEY  CLUSTERED ([IdCity] ASC)
go

ALTER TABLE [City]
	ADD CONSTRAINT [XAK1City] UNIQUE ([Name]  ASC)
go

ALTER TABLE [City]
	ADD CONSTRAINT [XAK2City] UNIQUE ([PostalCode]  ASC)
go

ALTER TABLE [Courier]
	ADD CONSTRAINT [XPKCourier] PRIMARY KEY  CLUSTERED ([IdCour] ASC)
go

ALTER TABLE [Courier]
	ADD CONSTRAINT [XAK1Courier] UNIQUE ([IdVeh]  ASC)
go

ALTER TABLE [CourierRequest]
	ADD CONSTRAINT [XPKCourierRequest] PRIMARY KEY  CLUSTERED ([IdCourReq] ASC)
go

ALTER TABLE [CourierRequest]
	ADD CONSTRAINT [XAK1CourierRequest] UNIQUE ([IdUser]  ASC)
go

ALTER TABLE [District]
	ADD CONSTRAINT [XPKDistrict] PRIMARY KEY  CLUSTERED ([IdDis] ASC)
go

ALTER TABLE [District]
	ADD CONSTRAINT [XAK1District] UNIQUE ([Name]  ASC)
go

ALTER TABLE [District]
	ADD CONSTRAINT [XAK2District] UNIQUE ([XCoordinate]  ASC,[YCoordinate]  ASC)
go

ALTER TABLE [Drive]
	ADD CONSTRAINT [XPKDrive] PRIMARY KEY  CLUSTERED ([IdDrive] ASC)
go

ALTER TABLE [Drive]
	ADD CONSTRAINT [XAK1Drive] UNIQUE ([IdCour]  ASC)
go

ALTER TABLE [Package]
	ADD CONSTRAINT [XPKPackage] PRIMARY KEY  CLUSTERED ([IdPack] ASC)
go

ALTER TABLE [TransportOffer]
	ADD CONSTRAINT [XPKTransportOffer] PRIMARY KEY  CLUSTERED ([IdTranOff] ASC)
go

ALTER TABLE [User]
	ADD CONSTRAINT [XPKUser] PRIMARY KEY  CLUSTERED ([IdUser] ASC)
go

ALTER TABLE [User]
	ADD CONSTRAINT [XAK1User] UNIQUE ([Username]  ASC)
go

ALTER TABLE [Vehicle]
	ADD CONSTRAINT [XPKVehicle] PRIMARY KEY  CLUSTERED ([IdVeh] ASC)
go

ALTER TABLE [Vehicle]
	ADD CONSTRAINT [XAK1Vehicle] UNIQUE ([LicencePlateNumber]  ASC)
go


ALTER TABLE [Administrator]
	ADD CONSTRAINT [R_3] FOREIGN KEY ([IdAdm]) REFERENCES [User]([IdUser])
		ON DELETE CASCADE
		ON UPDATE CASCADE
go


ALTER TABLE [Courier]
	ADD CONSTRAINT [R_2] FOREIGN KEY ([IdCour]) REFERENCES [User]([IdUser])
		ON DELETE CASCADE
		ON UPDATE CASCADE
go

ALTER TABLE [Courier]
	ADD CONSTRAINT [R_4] FOREIGN KEY ([IdVeh]) REFERENCES [Vehicle]([IdVeh])
		ON DELETE NO ACTION
		ON UPDATE CASCADE
go


ALTER TABLE [CourierRequest]
	ADD CONSTRAINT [R_13] FOREIGN KEY ([IdUser]) REFERENCES [User]([IdUser])
		ON DELETE NO ACTION
		ON UPDATE CASCADE
go

ALTER TABLE [CourierRequest]
	ADD CONSTRAINT [R_14] FOREIGN KEY ([IdVeh]) REFERENCES [Vehicle]([IdVeh])
		ON DELETE NO ACTION
		ON UPDATE CASCADE
go


ALTER TABLE [District]
	ADD CONSTRAINT [R_1] FOREIGN KEY ([IdCity]) REFERENCES [City]([IdCity])
		ON DELETE NO ACTION
		ON UPDATE CASCADE
go


ALTER TABLE [Drive]
	ADD CONSTRAINT [R_16] FOREIGN KEY ([IdCour]) REFERENCES [Courier]([IdCour])
		ON DELETE NO ACTION
		ON UPDATE CASCADE
go


ALTER TABLE [Package]
	ADD CONSTRAINT [R_5] FOREIGN KEY ([IdUser]) REFERENCES [User]([IdUser])
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
go

ALTER TABLE [Package]
	ADD CONSTRAINT [R_7] FOREIGN KEY ([IdDisFrom]) REFERENCES [District]([IdDis])
		ON DELETE NO ACTION
		ON UPDATE CASCADE
go

ALTER TABLE [Package]
	ADD CONSTRAINT [R_8] FOREIGN KEY ([IdDisTo]) REFERENCES [District]([IdDis])
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
go

ALTER TABLE [Package]
	ADD CONSTRAINT [R_15] FOREIGN KEY ([IdCour]) REFERENCES [Courier]([IdCour])
		ON DELETE NO ACTION
		ON UPDATE CASCADE
go


ALTER TABLE [TransportOffer]
	ADD CONSTRAINT [R_10] FOREIGN KEY ([IdPack]) REFERENCES [Package]([IdPack])
		ON DELETE NO ACTION
		ON UPDATE CASCADE
go

ALTER TABLE [TransportOffer]
	ADD CONSTRAINT [R_11] FOREIGN KEY ([IdCour]) REFERENCES [Courier]([IdCour])
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
go

CREATE TRIGGER [TR_TransportOffer_AcceptAnOffer]
ON [TransportOffer]
AFTER DELETE
AS
BEGIN
	DECLARE @IdPack INT

	SELECT @IdPack = [IdPack]
	FROM [deleted]

	DELETE FROM [TransportOffer]
	WHERE [IdPack] = @IdPack
END
go

CREATE PROCEDURE [SP_GrantCourierRequest]
    @Username VARCHAR(100),
    @Granted BIT OUTPUT
AS
BEGIN
	BEGIN TRY
		DECLARE @IdUser	INT
		DECLARE @IdVeh INT

		SELECT @IdUser = [IdUser]
		FROM [User]
		WHERE [Username] = @Username

		IF @IdUser IS NULL
		BEGIN
			SET @Granted = 0
			RETURN
		END

		SELECT @IdVeh = [IdVeh]
		FROM [CourierRequest]
		WHERE [IdUser] = @IdUser

		IF @IdVeh IS NULL
		BEGIN
			SET @Granted = 0
			RETURN
		END

		BEGIN TRANSACTION
			INSERT
			INTO [Courier]
			([IdCour], [IdVeh])
			VALUES
			(@IdUser, @IdVeh)

			DELETE
			FROM [CourierRequest]
			WHERE [IdUser] = @IdUser

			SET @Granted = 1
		COMMIT TRANSACTION
	END TRY
	BEGIN CATCH
		SET @Granted = 0
		ROLLBACK TRANSACTION
	END CATCH
END
go
